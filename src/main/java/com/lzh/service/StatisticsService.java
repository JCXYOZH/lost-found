package com.lzh.service;

import com.lzh.common.ServiceException;
import com.lzh.common.TransactionManager;
import com.lzh.vo.StatisticsVO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.*;

public class StatisticsService {
    private final TransactionManager tx;
    public StatisticsService(TransactionManager tx){this.tx=tx;}
    public StatisticsVO load(int range){
        if(range!=7&&range!=30)throw new ServiceException(400,"VALIDATION_ERROR","统计范围只能是7天或30天");
        return tx.read(c->build(c,range));
    }
    private StatisticsVO build(Connection c,int range)throws Exception{
        StatisticsVO vo=new StatisticsVO();
        vo.setLocationDistribution(group(c,"SELECT l.name,COUNT(*) FROM item i JOIN campus_location l ON l.id=i.location_id WHERE i.deleted=0 AND i.status IN ('published','matched','claimed','completed') GROUP BY l.id,l.name ORDER BY COUNT(*) DESC"));
        vo.setCategoryDistribution(group(c,"SELECT c.name,COUNT(*) FROM item i JOIN category c ON c.id=i.category_id WHERE i.deleted=0 AND i.status IN ('published','matched','claimed','completed') GROUP BY c.id,c.name ORDER BY COUNT(*) DESC"));
        vo.setTypeDistribution(group(c,"SELECT i.item_type,COUNT(*) FROM item i WHERE i.deleted=0 AND i.status IN ('published','matched','claimed','completed') GROUP BY i.item_type ORDER BY i.item_type"));
        vo.setStatusDistribution(group(c,"SELECT status,COUNT(*) FROM item WHERE deleted=0 GROUP BY status ORDER BY status"));
        long pending=0,processed=0;
        try(PreparedStatement ps=c.prepareStatement("SELECT status,COUNT(*) FROM claim GROUP BY status");ResultSet rs=ps.executeQuery()){while(rs.next()){String s=rs.getString(1);long n=rs.getLong(2);if("pending".equals(s))pending+=n;else if("approved".equals(s)||"rejected".equals(s))processed+=n;}}
        long denominator=pending+processed;vo.setClaimCompletionRate(denominator==0?0.0:Math.round(processed*10000.0/denominator)/100.0);
        LocalDate start=LocalDate.now().minusDays(range-1);Map<String,long[]> trend=new LinkedHashMap<>();for(int i=0;i<range;i++){LocalDate d=start.plusDays(i);trend.put(d.toString(),new long[]{0,0});}
        try(PreparedStatement ps=c.prepareStatement("SELECT DATE(created_at),item_type,COUNT(*) FROM item WHERE deleted=0 AND created_at>=? GROUP BY DATE(created_at),item_type")){ps.setObject(1,start.atStartOfDay());try(ResultSet rs=ps.executeQuery()){while(rs.next()){String date=rs.getDate(1).toLocalDate().toString();long[] counts=trend.get(date);if(counts!=null){if("LOST".equals(rs.getString(2)))counts[0]+=rs.getLong(3);else if("FOUND".equals(rs.getString(2)))counts[1]+=rs.getLong(3);}}}}
        List<StatisticsVO.TrendValue> values=new ArrayList<>();for(Map.Entry<String,long[]> e:trend.entrySet())values.add(new StatisticsVO.TrendValue(e.getKey(),e.getValue()[0],e.getValue()[1]));vo.setPublishTrend(values);return vo;
    }
    private List<StatisticsVO.NameValue> group(Connection c,String sql)throws Exception{List<StatisticsVO.NameValue> list=new ArrayList<>();try(PreparedStatement ps=c.prepareStatement(sql);ResultSet rs=ps.executeQuery()){while(rs.next())list.add(new StatisticsVO.NameValue(rs.getString(1),rs.getLong(2)));}return list;}
}
