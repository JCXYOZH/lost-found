package com.lzh.dao;

import com.lzh.common.Constants;
import com.lzh.dto.ItemPublishDTO;
import com.lzh.dto.ItemSearchDTO;
import com.lzh.model.Item;
import com.lzh.vo.ItemListVO;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ItemDao extends BaseDao {
    private static final String COLUMNS = "id,user_id,category_id,location_id,location_detail,item_type,title,description,keywords,event_time,color,brand,contact_info,status,review_reason,missing_fields,reviewed_by,reviewed_at,deleted,created_at,updated_at";

    public long insert(Connection connection, Item item) throws SQLException {
        return insert(connection, "INSERT INTO item(user_id,category_id,location_id,location_detail,item_type,title,description,keywords,event_time,color,brand,contact_info,status,review_reason,missing_fields,deleted) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,0)",
                item.getUserId(), item.getCategoryId(), item.getLocationId(), item.getLocationDetail(), item.getItemType(),
                item.getTitle(), item.getDescription(), item.getKeywords(), item.getEventTime(), item.getColor(), item.getBrand(),
                item.getContactInfo(), item.getStatus(), item.getReviewReason(), item.getMissingFields());
    }

    public Item findById(Connection connection, long id, boolean includeDeleted) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM item WHERE id=?" + (includeDeleted ? "" : " AND deleted=0");
        return queryOne(connection, sql, this::map, id);
    }

    public int updateEditable(Connection connection, long itemId, ItemPublishDTO dto, String keywords, String missingFields) throws SQLException {
        return update(connection, "UPDATE item SET category_id=?,location_id=?,location_detail=?,item_type=?,title=?,description=?,keywords=?,event_time=?,color=?,brand=?,contact_info=?,status='pending',review_reason=NULL,reviewed_by=NULL,reviewed_at=NULL,missing_fields=? WHERE id=?",
                dto.getCategoryId(), dto.getLocationId(), dto.getLocationDetail(), dto.getItemType(), dto.getTitle(), dto.getDescription(),
                keywords, dto.getEventTime(), dto.getColor(), dto.getBrand(), dto.getContactInfo(), missingFields, itemId);
    }

    public int updateFormalFields(Connection connection, long itemId, Long categoryId, String keywords, String missingFields) throws SQLException {
        return update(connection, "UPDATE item SET category_id=COALESCE(?,category_id),keywords=COALESCE(?,keywords),missing_fields=COALESCE(?,missing_fields) WHERE id=?",
                categoryId, keywords, missingFields, itemId);
    }

    public int updateStatus(Connection connection, long id, String status, Long reviewerId, String reason) throws SQLException {
        return update(connection, "UPDATE item SET status=?,reviewed_by=?,review_reason=?,reviewed_at=CASE WHEN ?='pending' THEN NULL ELSE NOW(3) END WHERE id=?",
                status, reviewerId, reason, status, id);
    }

    public int updateStatusSimple(Connection connection, long id, String status) throws SQLException {
        return update(connection, "UPDATE item SET status=? WHERE id=?", status, id);
    }

    public int logicalDelete(Connection connection, long id) throws SQLException {
        return update(connection, "UPDATE item SET deleted=1,status='closed' WHERE id=?", id);
    }

    public long countSearch(Connection connection, ItemSearchDTO search) throws SQLException {
        List<Object> args = new ArrayList<>();
        String sql = "SELECT COUNT(*) FROM item i JOIN category c ON c.id=i.category_id JOIN campus_location l ON l.id=i.location_id WHERE " + where(search, args);
        Long count = queryOne(connection, sql, rs -> rs.getLong(1), args.toArray());
        return count == null ? 0 : count;
    }

    public List<ItemListVO> search(Connection connection, ItemSearchDTO search, int offset, int size) throws SQLException {
        List<Object> args = new ArrayList<>();
        String where = where(search, args);
        String sql = "SELECT i.id,i.item_type,i.title,i.description,i.location_detail,i.event_time,i.status,i.created_at,c.name AS category_name,l.name AS location_name," +
                "(SELECT im.relative_path FROM item_image im WHERE im.item_id=i.id AND im.deleted=0 ORDER BY im.sort_no,im.id LIMIT 1) AS cover_image " +
                "FROM item i JOIN category c ON c.id=i.category_id JOIN campus_location l ON l.id=i.location_id WHERE " + where +
                " ORDER BY i.created_at DESC LIMIT ?, ?";
        args.add(offset); args.add(size);
        return query(connection, sql, this::mapListVo, args.toArray());
    }

    private String where(ItemSearchDTO search, List<Object> args) {
        StringBuilder sql = new StringBuilder("i.deleted=0");
        String status = search.getStatus();
        if ("public".equals(status)) { sql.append(" AND i.status IN ('published','matched','claimed','completed')"); }
        else if (status != null && !status.isEmpty()) { sql.append(" AND i.status=?"); args.add(status); }
        if (search.getItemType() != null && !search.getItemType().isEmpty()) { sql.append(" AND i.item_type=?"); args.add(search.getItemType()); }
        if (search.getCategoryId() != null) { sql.append(" AND i.category_id=?"); args.add(search.getCategoryId()); }
        if (search.getLocationId() != null) { sql.append(" AND i.location_id=?"); args.add(search.getLocationId()); }
        if (search.getStartTime() != null) { sql.append(" AND i.event_time>=?"); args.add(search.getStartTime()); }
        if (search.getEndTime() != null) { sql.append(" AND i.event_time<=?"); args.add(search.getEndTime()); }
        if (search.getKeyword() != null && !search.getKeyword().trim().isEmpty()) {
            sql.append(" AND (i.title LIKE ? OR i.description LIKE ? OR i.color LIKE ? OR i.brand LIKE ? OR i.location_detail LIKE ? OR CAST(i.keywords AS CHAR) LIKE ?)");
            String like = "%" + search.getKeyword().trim() + "%";
            for (int i = 0; i < 6; i++) { args.add(like); }
        }
        return sql.toString();
    }

    public List<ItemListVO> listByUser(Connection connection, long userId, int offset, int size) throws SQLException {
        return query(connection, "SELECT i.id,i.item_type,i.title,i.description,i.location_detail,i.event_time,i.status,i.created_at,c.name AS category_name,l.name AS location_name," +
                        "(SELECT im.relative_path FROM item_image im WHERE im.item_id=i.id AND im.deleted=0 ORDER BY im.sort_no,im.id LIMIT 1) AS cover_image " +
                        "FROM item i JOIN category c ON c.id=i.category_id JOIN campus_location l ON l.id=i.location_id WHERE i.user_id=? AND i.deleted=0 ORDER BY i.created_at DESC LIMIT ?,?",
                this::mapListVo, userId, offset, size);
    }

    public long countByUser(Connection connection, long userId) throws SQLException {
        Long count = queryOne(connection, "SELECT COUNT(*) FROM item WHERE user_id=? AND deleted=0", rs -> rs.getLong(1), userId);
        return count == null ? 0 : count;
    }

    public List<Item> findMatchCandidates(Connection connection, Item source, int limit) throws SQLException {
        String opposite = Constants.ITEM_LOST.equals(source.getItemType()) ? Constants.ITEM_FOUND : Constants.ITEM_LOST;
        return query(connection, "SELECT " + COLUMNS + " FROM item WHERE deleted=0 AND status='published' AND item_type=? AND id<>? AND (category_id=? OR ABS(TIMESTAMPDIFF(HOUR,event_time,?))<=168) ORDER BY created_at DESC LIMIT ?",
                this::map, opposite, source.getId(), source.getCategoryId(), source.getEventTime(), limit);
    }

    public List<Item> listRecommendationCandidates(Connection connection, long userId, int limit) throws SQLException {
        return query(connection, "SELECT " + COLUMNS + " FROM item i WHERE i.deleted=0 AND i.status IN ('published','matched') AND i.user_id<>? " +
                        "AND NOT EXISTS (SELECT 1 FROM user_browse_history h WHERE h.user_id=? AND h.item_id=i.id) " +
                        "AND NOT EXISTS (SELECT 1 FROM favorite f WHERE f.user_id=? AND f.item_id=i.id) " +
                        "ORDER BY (i.category_id IN (SELECT fi.category_id FROM favorite ff JOIN item fi ON fi.id=ff.item_id WHERE ff.user_id=?)) DESC, i.created_at DESC LIMIT ?",
                this::map, userId, userId, userId, userId, limit);
    }

    public List<Item> findPublishedByIds(Connection connection, List<Long> ids) throws SQLException {
        if (ids == null || ids.isEmpty()) { return new ArrayList<>(); }
        StringBuilder sql = new StringBuilder("SELECT " + COLUMNS + " FROM item WHERE deleted=0 AND status IN ('published','matched') AND id IN (");
        for (int i = 0; i < ids.size(); i++) { if (i > 0) sql.append(','); sql.append('?'); }
        sql.append(')');
        return query(connection, sql.toString(), this::map, ids.toArray());
    }

    public Item findConfirmedPartner(Connection connection, long itemId) throws SQLException {
        return queryOne(connection, "SELECT " + prefixedColumns("i") + " FROM item i JOIN match_record m ON m.status='confirmed' AND (m.lost_item_id=i.id OR m.found_item_id=i.id) WHERE (m.lost_item_id=? OR m.found_item_id=?) AND i.id<>? LIMIT 1",
                this::map, itemId, itemId, itemId);
    }

    public List<ItemListVO> findConfirmedMatches(Connection connection, long itemId) throws SQLException {
        return query(connection, "SELECT i.id,i.item_type,i.title,i.description,i.location_detail,i.event_time,i.status,i.created_at,c.name AS category_name,l.name AS location_name," +
                        "(SELECT im.relative_path FROM item_image im WHERE im.item_id=i.id AND im.deleted=0 ORDER BY im.sort_no,im.id LIMIT 1) AS cover_image " +
                        "FROM match_record m JOIN item i ON i.id=IF(m.lost_item_id=?,m.found_item_id,m.lost_item_id) JOIN category c ON c.id=i.category_id JOIN campus_location l ON l.id=i.location_id WHERE m.status='confirmed' AND (m.lost_item_id=? OR m.found_item_id=?)",
                this::mapListVo, itemId, itemId, itemId);
    }

    private String prefixedColumns(String alias) {
        String[] names = COLUMNS.split(",");
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < names.length; i++) { if (i > 0) builder.append(','); builder.append(alias).append('.').append(names[i].trim()); }
        return builder.toString();
    }

    private Item map(ResultSet rs) throws SQLException {
        Item value = new Item();
        value.setId(rs.getLong("id")); value.setUserId(rs.getLong("user_id")); value.setCategoryId(rs.getLong("category_id")); value.setLocationId(rs.getLong("location_id"));
        value.setLocationDetail(rs.getString("location_detail")); value.setItemType(rs.getString("item_type")); value.setTitle(rs.getString("title")); value.setDescription(rs.getString("description"));
        value.setKeywords(rs.getString("keywords")); value.setEventTime(dateTime(rs,"event_time")); value.setColor(rs.getString("color")); value.setBrand(rs.getString("brand"));
        value.setContactInfo(rs.getString("contact_info")); value.setStatus(rs.getString("status")); value.setReviewReason(rs.getString("review_reason")); value.setMissingFields(rs.getString("missing_fields"));
        value.setReviewedBy(nullableLong(rs,"reviewed_by")); value.setReviewedAt(dateTime(rs,"reviewed_at")); value.setDeleted(rs.getBoolean("deleted"));
        value.setCreatedAt(dateTime(rs,"created_at")); value.setUpdatedAt(dateTime(rs,"updated_at")); return value;
    }

    private ItemListVO mapListVo(ResultSet rs) throws SQLException {
        ItemListVO value = new ItemListVO();
        value.setId(rs.getLong("id")); value.setItemType(rs.getString("item_type")); value.setTitle(rs.getString("title"));
        String description = rs.getString("description"); value.setSummary(description == null ? "" : (description.length() > 100 ? description.substring(0,100) + "…" : description));
        value.setCategoryName(rs.getString("category_name")); value.setLocationName(rs.getString("location_name")); value.setLocationDetail(rs.getString("location_detail"));
        value.setEventTime(dateTime(rs,"event_time")); value.setStatus(rs.getString("status")); value.setCoverImage(rs.getString("cover_image")); value.setCreatedAt(dateTime(rs,"created_at")); return value;
    }
}
