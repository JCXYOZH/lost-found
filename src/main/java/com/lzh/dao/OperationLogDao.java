package com.lzh.dao;

import com.lzh.model.OperationLog;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class OperationLogDao extends BaseDao {
    public long insert(Connection c,OperationLog l) throws SQLException { return insert(c,"INSERT INTO operation_log(user_id,operation_type,target_type,target_id,request_uri,ip_address,result,detail) VALUES(?,?,?,?,?,?,?,?)",l.getUserId(),l.getOperationType(),l.getTargetType(),l.getTargetId(),l.getRequestUri(),l.getIpAddress(),l.getResult(),l.getDetail()); }
    public List<OperationLog> list(Connection c,int offset,int size) throws SQLException { return query(c,"SELECT id,user_id,operation_type,target_type,target_id,request_uri,ip_address,result,detail,created_at FROM operation_log ORDER BY created_at DESC LIMIT ?,?",this::map,offset,size); }
    public long count(Connection c) throws SQLException { Long n=queryOne(c,"SELECT COUNT(*) FROM operation_log",r->r.getLong(1)); return n==null?0:n; }
    private OperationLog map(ResultSet r) throws SQLException { OperationLog v=new OperationLog(); v.setId(r.getLong("id")); v.setUserId(nullableLong(r,"user_id")); v.setOperationType(r.getString("operation_type")); v.setTargetType(r.getString("target_type")); v.setTargetId(nullableLong(r,"target_id")); v.setRequestUri(r.getString("request_uri")); v.setIpAddress(r.getString("ip_address")); v.setResult(r.getString("result")); v.setDetail(r.getString("detail")); v.setCreatedAt(dateTime(r,"created_at")); return v; }
}
