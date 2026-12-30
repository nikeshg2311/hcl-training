package com.hcl.jfs27.kb;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class Ownership {
    private final JdbcTemplate db;

    public Ownership(JdbcTemplate db) { this.db = db; }

    public boolean author(String username, Long id) {
        return db.queryForObject("select count(*) from kb_author_account where username=? and user_id=?",
                Integer.class, username, id) == 1;
    }

    public boolean article(String username, Long id) {
        return db.queryForObject("""
                select count(*) from kb_author_account a
                join kb_article k on a.user_id=k.author_id
                where a.username=? and k.article_id=?
                """, Integer.class, username, id) == 1;
    }
}
