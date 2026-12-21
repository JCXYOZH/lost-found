package com.lzh.service;

import com.lzh.ai.AiFallbackHandler;
import com.lzh.common.*;
import com.lzh.dao.*;
import com.lzh.dto.ItemPublishDTO;
import com.lzh.dto.ItemSearchDTO;
import com.lzh.dto.UploadedFile;
import com.lzh.model.*;
import com.lzh.vo.ItemDetailVO;
import com.lzh.vo.AiResultVO;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ItemService {
    private static final Map<String, String> MIME_BY_EXT = new HashMap<>();
    static {
        MIME_BY_EXT.put("jpg", "image/jpeg"); MIME_BY_EXT.put("jpeg", "image/jpeg");
        MIME_BY_EXT.put("png", "image/png"); MIME_BY_EXT.put("webp", "image/webp");
    }

    private final TransactionManager tx;
    private final Path uploadRoot;
    private final UserDao userDao = new UserDao();
    private final CategoryDao categoryDao = new CategoryDao();
    private final LocationDao locationDao = new LocationDao();
    private final ItemDao itemDao = new ItemDao();
    private final ItemImageDao imageDao = new ItemImageDao();
    private final FavoriteDao favoriteDao = new FavoriteDao();
    private final CommentDao commentDao = new CommentDao();
    private final BrowseHistoryDao browseDao = new BrowseHistoryDao();
    private final OperationLogService logs;
    private final AiFallbackHandler fallback;

    public ItemService(TransactionManager tx, Path uploadRoot, OperationLogService logs, AiFallbackHandler fallback) {
        this.tx = tx; this.uploadRoot = uploadRoot; this.logs = logs; this.fallback = fallback;
    }

    public PageResult<com.lzh.vo.ItemListVO> search(ItemSearchDTO dto) {
        int page = dto.getPage() == null ? 1 : Math.max(1, dto.getPage());
        int requestedSize = dto.getPageSize() == null ? Constants.DEFAULT_PAGE_SIZE : dto.getPageSize();
        int pageSize = requestedSize == 20 || requestedSize == 50 ? requestedSize : Constants.DEFAULT_PAGE_SIZE;
        dto.setPage(page); dto.setPageSize(pageSize);
        dto.setKeyword(ValidationUtil.optional(dto.getKeyword(), 80, "关键词"));
        return tx.read(connection -> {
            long total = itemDao.countSearch(connection, dto);
            List<com.lzh.vo.ItemListVO> items = itemDao.search(connection, dto, (page - 1) * pageSize, pageSize);
            return new PageResult<>(items, page, pageSize, total);
        });
    }

    public ItemDetailVO detail(long itemId, Long viewerId, String viewerRole, String requestUri, String ipAddress) {
        return tx.transaction(connection -> {
            Item item = itemDao.findById(connection, itemId, false);
            if (item == null || !canView(item, viewerId, viewerRole)) {
                throw new ServiceException(404, "NOT_FOUND", "物品信息不存在");
            }
            ItemDetailVO vo = new ItemDetailVO();
            vo.setItem(item);
            Category category = categoryDao.findById(connection, item.getCategoryId());
            CampusLocation location = locationDao.findById(connection, item.getLocationId());
            User publisher = userDao.findById(connection, item.getUserId());
            vo.setCategoryName(category == null ? null : category.getName());
            vo.setLocationName(location == null ? null : location.getName());
            vo.setPublisherNickname(publisher == null ? "用户" : publisher.getNickname());
            boolean privileged = (viewerId != null && (Objects.equals(viewerId, item.getUserId()) || Constants.ROLE_ADMIN.equals(viewerRole)));
            vo.setMaskedContact(privileged ? item.getContactInfo() : maskContact(item.getContactInfo()));
            vo.setImages(imageDao.listByItem(connection, itemId));
            vo.setComments(commentDao.listVisibleByItem(connection, itemId, 0, 50));
            vo.setFavorited(viewerId != null && favoriteDao.exists(connection, viewerId, itemId));
            vo.setConfirmedMatches(itemDao.findConfirmedMatches(connection, itemId));
            if (viewerId != null && !Objects.equals(viewerId, item.getUserId())) {
                browseDao.record(connection, viewerId, itemId);
            }
            return vo;
        });
    }

    private boolean canView(Item item, Long viewerId, String viewerRole) {
        if (Constants.ROLE_ADMIN.equals(viewerRole)) return true;
        if (viewerId != null && Objects.equals(viewerId, item.getUserId())) return true;
        return !Constants.ITEM_PENDING.equals(item.getStatus()) && !Constants.ITEM_REJECTED.equals(item.getStatus());
    }

    public long publish(long userId, ItemPublishDTO dto, String requestUri, String ipAddress) {
        Item item = validateItem(dto);
        item.setUserId(userId);
        List<PreparedFile> prepared = prepareImages(dto.getImages());
        try {
            return tx.transaction(connection -> {
                long id = itemDao.insert(connection, item);
                for (int i = 0; i < prepared.size(); i++) {
                    PreparedFile file = prepared.get(i);
                    ItemImage image = new ItemImage();
                    image.setItemId(id); image.setRelativePath(file.relativePath); image.setOriginalName(file.originalName);
                    image.setMimeType(file.mimeType); image.setFileSize((long) file.content.length); image.setSortNo(i);
                    imageDao.insert(connection, image);
                }
                AiResultVO missing = fallback.completeness(dto);
                String missingJson = JsonUtil.toJson(missing.getMissingFields());
                String keywordsJson = JsonUtil.toJson(missing.getKeywords());
                itemDao.updateFormalFields(connection, id, null, keywordsJson, missingJson);
                AiSuggestion suggestion = new AiSuggestion();
                suggestion.setScenario("ITEM_COMPLETENESS"); suggestion.setTargetType("ITEM"); suggestion.setTargetId(id);
                suggestion.setKeywords(keywordsJson); suggestion.setMissingFields(missingJson); suggestion.setStatus(Constants.AI_INFORMATIONAL);
                suggestion.setModelName("rule-fallback"); suggestion.setDegraded(true);
                new AiSuggestionDao().insert(connection, suggestion);
                logs.record(connection, userId, "ITEM_PUBLISH", "ITEM", id, requestUri, ipAddress, "success", OperationLogService.detail("itemType", item.getItemType()));
                return id;
            });
        } catch (RuntimeException ex) {
            cleanupFiles(prepared);
            throw ex;
        }
    }

    public Item editable(long userId, long itemId) {
        return tx.read(connection -> {
            Item item = itemDao.findById(connection, itemId, false);
            if (item == null) throw new ServiceException(404, "NOT_FOUND", "物品信息不存在");
            if (!Objects.equals(userId, item.getUserId())) throw new ServiceException(403, "FORBIDDEN", "只能编辑自己发布的信息");
            if (!Constants.ITEM_PENDING.equals(item.getStatus()) && !Constants.ITEM_REJECTED.equals(item.getStatus())) {
                throw new ServiceException(409, "INVALID_STATE", "仅待审核或已驳回的信息可以修改");
            }
            return item;
        });
    }
    public void edit(long userId, ItemPublishDTO dto, String requestUri, String ipAddress) {
        if (dto.getItemId() == null) throw new ServiceException(400, "VALIDATION_ERROR", "缺少物品编号");
        Item valid = validateItem(dto);
        List<PreparedFile> prepared = prepareImages(dto.getImages());
        try {
            tx.transaction(connection -> {
                Item current = itemDao.findById(connection, dto.getItemId(), false);
                if (current == null) throw new ServiceException(404, "NOT_FOUND", "物品信息不存在");
                if (current.getUserId() != userId) throw new ServiceException(403, "FORBIDDEN", "只能修改自己发布的信息");
                if (!Constants.ITEM_PENDING.equals(current.getStatus()) && !Constants.ITEM_REJECTED.equals(current.getStatus())) {
                    throw new ServiceException(409, "INVALID_STATE", "仅待审核或已驳回的信息可以修改");
                }
                itemDao.updateEditable(connection, current.getId(), dto, JsonUtil.toJson(fallback.extractKeywords(dto.getTitle()+" "+dto.getDescription())), JsonUtil.toJson(fallback.completeness(dto).getMissingFields()));
                if (!prepared.isEmpty()) {
                    imageDao.softDeleteByItem(connection, current.getId());
                    for (int i = 0; i < prepared.size(); i++) {
                        PreparedFile file = prepared.get(i); ItemImage image = new ItemImage();
                        image.setItemId(current.getId()); image.setRelativePath(file.relativePath); image.setOriginalName(file.originalName);
                        image.setMimeType(file.mimeType); image.setFileSize((long) file.content.length); image.setSortNo(i); imageDao.insert(connection, image);
                    }
                }
                logs.record(connection, userId, "ITEM_EDIT", "ITEM", current.getId(), requestUri, ipAddress, "success", null);
                return null;
            });
        } catch (RuntimeException ex) { cleanupFiles(prepared); throw ex; }
    }

    public void delete(long actorId, String role, long itemId, String requestUri, String ipAddress) {
        tx.transaction(connection -> {
            Item item = itemDao.findById(connection, itemId, false);
            if (item == null) throw new ServiceException(404, "NOT_FOUND", "物品信息不存在");
            if (!Constants.ROLE_ADMIN.equals(role) && item.getUserId() != actorId) throw new ServiceException(403, "FORBIDDEN", "无权删除该信息");
            if (!Constants.ROLE_ADMIN.equals(role) && (Constants.ITEM_CLAIMED.equals(item.getStatus()) || Constants.ITEM_COMPLETED.equals(item.getStatus()))) {
                throw new ServiceException(409, "INVALID_STATE", "认领中或已完成的物品不能删除");
            }
            itemDao.logicalDelete(connection, itemId);
            logs.record(connection, actorId, "ITEM_DELETE", "ITEM", itemId, requestUri, ipAddress, "success", null);
            return null;
        });
    }

    public boolean toggleFavorite(long userId, long itemId, String requestUri, String ipAddress) {
        return tx.transaction(connection -> {
            Item item = itemDao.findById(connection, itemId, false);
            if (item == null || !canView(item, userId, Constants.ROLE_USER) || Constants.ITEM_PENDING.equals(item.getStatus())) throw new ServiceException(404, "NOT_FOUND", "物品信息不存在");
            boolean now;
            if (favoriteDao.exists(connection, userId, itemId)) { favoriteDao.delete(connection, userId, itemId); now = false; }
            else { favoriteDao.insert(connection, userId, itemId); now = true; }
            logs.record(connection, userId, "ITEM_FAVORITE", "ITEM", itemId, requestUri, ipAddress, "success", OperationLogService.detail("favorited", now));
            return now;
        });
    }

    public ImageResource readImage(long imageId, Long viewerId, String viewerRole) {
        return tx.read(connection -> {
            ItemImage image = imageDao.findById(connection, imageId);
            if (image == null || Boolean.TRUE.equals(image.getDeleted())) throw new ServiceException(404, "NOT_FOUND", "图片不存在");
            Item item = itemDao.findById(connection, image.getItemId(), false);
            if (item == null || !canView(item, viewerId, viewerRole)) throw new ServiceException(403, "FORBIDDEN", "无权查看该图片");
            Path root = uploadRoot.toAbsolutePath().normalize();
            Path path = root.resolve(image.getRelativePath()).normalize();
            if (!path.startsWith(root) || !Files.isRegularFile(path)) throw new ServiceException(404, "NOT_FOUND", "图片文件不存在");
            if (Files.size(path) > Constants.MAX_ITEM_IMAGE_BYTES) throw new ServiceException(500, "FILE_ERROR", "图片文件异常");
            return new ImageResource(Files.readAllBytes(path), image.getMimeType());
        });
    }

    public PageResult<com.lzh.vo.ItemListVO> myItems(long userId, int page, int pageSize) {
        int p=Math.max(1,page), s=Math.max(1,Math.min(50,pageSize));
        return tx.read(connection -> new PageResult<>(itemDao.listByUser(connection,userId,(p-1)*s,s),p,s,itemDao.countByUser(connection,userId)));
    }

    public PageResult<com.lzh.vo.ItemListVO> favorites(long userId, int page, int pageSize) {
        int p=Math.max(1,page), s=Math.max(1,Math.min(50,pageSize));
        return tx.read(connection -> new PageResult<>(favoriteDao.listByUser(connection,userId,(p-1)*s,s),p,s,favoriteDao.countByUser(connection,userId)));
    }

    private Item validateItem(ItemPublishDTO dto) {
        String type = dto.getItemType() == null ? "" : dto.getItemType().trim().toUpperCase();
        if (!Constants.ITEM_LOST.equals(type) && !Constants.ITEM_FOUND.equals(type)) throw new ServiceException(400,"VALIDATION_ERROR","物品类型必须是 LOST 或 FOUND");
        if (dto.getCategoryId() == null || dto.getLocationId() == null) throw new ServiceException(400,"VALIDATION_ERROR","分类和地点不能为空");
        ValidationUtil.eventTime(dto.getEventTime());
        Item item = new Item();
        item.setItemType(type); item.setCategoryId(dto.getCategoryId()); item.setLocationId(dto.getLocationId());
        item.setLocationDetail(ValidationUtil.optional(dto.getLocationDetail(),120,"具体位置"));
        item.setTitle(ValidationUtil.required(dto.getTitle(),"标题",120));
        item.setDescription(ValidationUtil.required(dto.getDescription(),"描述",5000));
        item.setColor(ValidationUtil.optional(dto.getColor(),50,"颜色")); item.setBrand(ValidationUtil.optional(dto.getBrand(),80,"品牌"));
        item.setContactInfo(ValidationUtil.required(dto.getContactInfo(),"联系方式",200)); item.setEventTime(dto.getEventTime()); item.setStatus(Constants.ITEM_PENDING);
        if (!categoryDaoActive(item.getCategoryId()) || !locationDaoActive(item.getLocationId())) throw new ServiceException(400,"VALIDATION_ERROR","分类或地点不可用");
        dto.setItemType(type); dto.setTitle(item.getTitle()); dto.setDescription(item.getDescription()); dto.setLocationDetail(item.getLocationDetail());
        dto.setColor(item.getColor()); dto.setBrand(item.getBrand()); dto.setContactInfo(item.getContactInfo());
        return item;
    }

    private boolean categoryDaoActive(long id) { return tx.read(c -> categoryDao.existsActive(c,id)); }
    private boolean locationDaoActive(long id) { return tx.read(c -> locationDao.existsActive(c,id)); }

    private List<PreparedFile> prepareImages(List<UploadedFile> uploads) {
        List<PreparedFile> result = new ArrayList<>();
        if (uploads == null) return result;
        if (uploads.size() > Constants.MAX_ITEM_IMAGES) throw new ServiceException(400,"UPLOAD_LIMIT","每条信息最多上传3张图片");
        try {
        for (UploadedFile upload : uploads) {
            validateImage(upload);
            String original = safeName(upload.getOriginalName());
            String ext = extension(original);
            String uuid = UUID.randomUUID().toString().replace("-","");
            LocalDate today = LocalDate.now();
            String relative = today.format(DateTimeFormatter.ofPattern("yyyyMM")) + "/" + today.format(DateTimeFormatter.ofPattern("dd")) + "/" + uuid + "." + ext;
            Path target = uploadRoot.resolve(relative).normalize();
            if (!target.startsWith(uploadRoot)) throw new ServiceException(400,"UPLOAD_ERROR","非法文件路径");
            try {
                Files.createDirectories(target.getParent());
                Files.write(target, upload.getContent(), StandardOpenOption.CREATE_NEW);
            } catch (IOException ex) { throw new ServiceException(500,"UPLOAD_ERROR","图片保存失败"); }
            result.add(new PreparedFile(relative, original, MIME_BY_EXT.get(ext), upload.getContent()));
        }
        } catch (RuntimeException ex) { cleanupFiles(result); throw ex; }
        return result;
    }

    private void validateImage(UploadedFile upload) {
        if (upload == null || upload.getContent() == null || upload.getContent().length == 0) throw new ServiceException(400,"UPLOAD_ERROR","图片内容为空");
        if (upload.getContent().length > Constants.MAX_ITEM_IMAGE_BYTES) throw new ServiceException(400,"UPLOAD_LIMIT","单张图片不能超过2MB");
        String original = safeName(upload.getOriginalName()); String ext = extension(original);
        if (!MIME_BY_EXT.containsKey(ext)) throw new ServiceException(400,"UPLOAD_TYPE","仅支持 jpg、jpeg、png、webp 图片");
        String declared = upload.getContentType() == null ? "" : upload.getContentType().toLowerCase(Locale.ROOT);
        if (!MIME_BY_EXT.get(ext).equals(declared)) throw new ServiceException(400,"UPLOAD_TYPE","图片 MIME 类型与扩展名不一致");
        if (!magicMatches(ext, upload.getContent())) throw new ServiceException(400,"UPLOAD_TYPE","图片文件头校验失败");
        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(upload.getContent()))) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new ServiceException(400,"UPLOAD_TYPE","图片内容无法识别");
            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                long pixels = (long) reader.getWidth(0) * (long) reader.getHeight(0);
                if (reader.getWidth(0) <= 0 || reader.getHeight(0) <= 0 || pixels > 25000000L) throw new ServiceException(400,"UPLOAD_TYPE","图片尺寸异常");
                if (reader.read(0) == null) throw new ServiceException(400,"UPLOAD_TYPE","图片解码失败");
            } finally { reader.dispose(); }
        } catch (ServiceException ex) { throw ex; } catch (Exception ex) { throw new ServiceException(400,"UPLOAD_TYPE","图片内容校验失败"); }
    }

    private boolean magicMatches(String ext, byte[] b) {
        if (("jpg".equals(ext) || "jpeg".equals(ext))) return b.length>=3 && (b[0]&255)==0xFF && (b[1]&255)==0xD8 && (b[2]&255)==0xFF;
        if ("png".equals(ext)) return b.length>=8 && (b[0]&255)==0x89 && b[1]==0x50 && b[2]==0x4E && b[3]==0x47 && b[4]==0x0D && b[5]==0x0A && b[6]==0x1A && b[7]==0x0A;
        return b.length>=12 && b[0]=='R' && b[1]=='I' && b[2]=='F' && b[3]=='F' && b[8]=='W' && b[9]=='E' && b[10]=='B' && b[11]=='P';
    }

    private String safeName(String name) {
        if (name == null) return "image";
        String safe;
        try { safe = Paths.get(name).getFileName().toString(); } catch (Exception ex) { safe = "image"; }
        safe = safe.replaceAll("[\\\\/\\p{Cntrl}]", "_");
        return safe.length() > 255 ? safe.substring(safe.length()-255) : safe;
    }
    private String extension(String name) { int i=name.lastIndexOf('.'); return i<0?"":name.substring(i+1).toLowerCase(Locale.ROOT); }
    private String maskContact(String contact) {
        if (contact == null) return "";
        if (contact.matches(".*1\\d{10}.*")) return contact.replaceAll("(1\\d{2})\\d{4}(\\d{4})","$1****$2");
        int at = contact.indexOf('@'); if (at > 1) return contact.substring(0,1) + "***" + contact.substring(at);
        if (contact.length() <= 4) return "****";
        return contact.substring(0,2) + "***" + contact.substring(contact.length()-2);
    }
    private void cleanupFiles(List<PreparedFile> files) {
        for (PreparedFile file : files) {
            try { Files.deleteIfExists(uploadRoot.resolve(file.relativePath).normalize()); } catch (IOException ignored) { }
        }
    }

    public static class ImageResource {
        private final byte[] content; private final String mimeType;
        public ImageResource(byte[] content,String mimeType){this.content=content;this.mimeType=mimeType;}
        public byte[] getContent(){return content;} public String getMimeType(){return mimeType;}
    }
    private static class PreparedFile {
        final String relativePath; final String originalName; final String mimeType; final byte[] content;
        PreparedFile(String relativePath,String originalName,String mimeType,byte[] content){this.relativePath=relativePath;this.originalName=originalName;this.mimeType=mimeType;this.content=content;}
    }
}
