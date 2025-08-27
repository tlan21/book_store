package com.library.management.sql;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.*;
import org.hibernate.engine.jdbc.internal.FormatStyle;
import java.util.*;

import java.util.LinkedHashMap;
import java.util.Map;
public class QueryJsonBuilder {
    private QueryJsonBuilder() {}

    public static String build(String captured) {
        try {
            ObjectMapper om = new ObjectMapper();
            ObjectNode root = om.createObjectNode();
            ArrayNode list = om.createArrayNode();
            root.set("list", list);

            if (captured == null || captured.isBlank()) {
                ObjectNode summary = om.createObjectNode();
                summary.put("total", 0);
                summary.put("unique", 0);
                root.set("summary", summary);
                return om.writeValueAsString(root);
            }

            // gom câu theo ';'
            String[] parts = captured.split(";\\s*(?:\\R|$)");
            LinkedHashMap<String,Integer> counts = new LinkedHashMap<>();
            int total = 0;
            for (String p : parts) {
                String q = p.strip();
                if (q.isEmpty()) continue;
                counts.merge(q, 1, Integer::sum);
                total++;
            }

            var fmt = FormatStyle.BASIC.getFormatter();
            int no = 1;
            for (var e : counts.entrySet()) {
                String formatted = fmt.format(e.getKey()).trim();
                if (!formatted.endsWith(";")) formatted += ";";

                ObjectNode item = om.createObjectNode();
                item.put("no", no++);
                item.put("count", e.getValue());
                item.put("type", guessType(formatted));
                item.put("table", guessTable(formatted));
                item.put("sql", formatted);
                list.add(item);
            }

            ObjectNode summary = om.createObjectNode();
            summary.put("total", total);
            summary.put("unique", counts.size());
            root.set("summary", summary);

            return om.writeValueAsString(root);
        } catch (Exception e) {
            // fallback: trả string đơn giản nếu có lỗi
            return "{\"list\":[],\"summary\":{\"total\":0,\"unique\":0}}";
        }
    }

    private static String guessType(String sql) {
        String u = sql.trim().toUpperCase(Locale.ROOT);
        if (u.startsWith("SELECT")) return "SELECT";
        if (u.startsWith("INSERT")) return "INSERT";
        if (u.startsWith("UPDATE")) return "UPDATE";
        if (u.startsWith("DELETE")) return "DELETE";
        return "OTHER";
    }
    private static String guessTable(String sql) {
        String u = sql.toUpperCase(Locale.ROOT);
        int i;
        if ((i = u.indexOf(" FROM ")) > 0) return wordAfter(sql, i+6);
        if ((i = u.indexOf(" INSERT INTO ")) > 0) return wordAfter(sql, i+12);
        if ((i = u.indexOf(" UPDATE ")) > 0) return wordAfter(sql, i+8);
        if ((i = u.indexOf(" DELETE FROM ")) > 0) return wordAfter(sql, i+13);
        return null;
    }
    private static String wordAfter(String s, int start) {
        String sub = s.substring(start).trim();
        int end = sub.indexOf(' ');
        return (end > 0) ? sub.substring(0, end).trim() : sub;
    }
}
