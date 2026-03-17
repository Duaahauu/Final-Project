package com.rikkei.forum.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AuditLogger {
    private static final Logger audit =
            LoggerFactory.getLogger("AUDIT");

    public static void log(String action, String user, String target) {

        audit.info("action={} user={} target={}",
                action,
                user,
                target);
    }
}
