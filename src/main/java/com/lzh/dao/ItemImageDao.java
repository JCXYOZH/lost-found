package com.lzh.dao;

import com.lzh.model.ItemImage;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class ItemImageDao extends BaseDao {
    public long insert(Connection connection, ItemImage image) throws SQLException {
        return insert(connection, "INSERT INTO item_image(item_id,relative_path,original_name,mime_type,file_size,sort_no,deleted) VALUES(?,?,?,?,?,?,0)",
                image.getItemId(), image.getRelativePath(), image.getOriginalName(), image.getMimeType(), image.getFileSize(), image.getSortNo());
    }
    public List<ItemImage> listByItem(Connection connection, long itemId) throws SQLException {
        return query(connection, "SELECT id,item_id,relative_path,original_name,mime_type,file_size,sort_no,deleted,created_at FROM item_image WHERE item_id=? AND deleted=0 ORDER BY sort_no,id", this::map, itemId);
    }
    public ItemImage findById(Connection connection, long id) throws SQLException {
        return queryOne(connection, "SELECT id,item_id,relative_path,original_name,mime_type,file_size,sort_no,deleted,created_at FROM item_image WHERE id=?", this::map, id);
    }
    public int softDeleteByItem(Connection connection, long itemId) throws SQLException {
        return update(connection, "UPDATE item_image SET deleted=1 WHERE item_id=? AND deleted=0", itemId);
    }
    public int softDelete(Connection connection, long id, long itemId) throws SQLException {
        return update(connection, "UPDATE item_image SET deleted=1 WHERE id=? AND item_id=?", id, itemId);
    }
    private ItemImage map(ResultSet rs) throws SQLException {
        ItemImage v = new ItemImage(); v.setId(rs.getLong("id")); v.setItemId(rs.getLong("item_id")); v.setRelativePath(rs.getString("relative_path"));
        v.setOriginalName(rs.getString("original_name")); v.setMimeType(rs.getString("mime_type")); v.setFileSize(rs.getLong("file_size")); v.setSortNo(rs.getInt("sort_no"));
        v.setDeleted(rs.getBoolean("deleted")); v.setCreatedAt(dateTime(rs,"created_at")); return v;
    }
}
