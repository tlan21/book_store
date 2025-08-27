package com.library.management.sql;
import org.hibernate.resource.jdbc.spi.StatementInspector;
public class QueryCaptureInspector implements StatementInspector{
    @Override
    public String inspect(String sql) {
        if (sql != null) {
            QueryCollector.add(sql.trim());
        }
        return sql; // phải trả lại để Hibernate tiếp tục thực thi
    }
}
