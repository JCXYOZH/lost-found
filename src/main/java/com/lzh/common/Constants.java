package com.lzh.common;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public final class Constants {
    public static final String ROLE_USER = "user";
    public static final String ROLE_ADMIN = "admin";

    public static final String USER_NORMAL = "normal";
    public static final String USER_DISABLED = "disabled";

    public static final String ITEM_LOST = "LOST";
    public static final String ITEM_FOUND = "FOUND";

    public static final String ITEM_PENDING = "pending";
    public static final String ITEM_PUBLISHED = "published";
    public static final String ITEM_MATCHED = "matched";
    public static final String ITEM_CLAIMED = "claimed";
    public static final String ITEM_COMPLETED = "completed";
    public static final String ITEM_CLOSED = "closed";
    public static final String ITEM_REJECTED = "rejected";

    public static final String CLAIM_PENDING = "pending";
    public static final String CLAIM_APPROVED = "approved";
    public static final String CLAIM_REJECTED = "rejected";
    public static final String CLAIM_CANCELED = "canceled";

    public static final String AI_PENDING = "pending";
    public static final String AI_ADOPTED = "adopted";
    public static final String AI_REJECTED = "rejected";
    public static final String AI_INFORMATIONAL = "informational";

    public static final String SESSION_USER_ID = "loginUserId";
    public static final String SESSION_USERNAME = "loginUsername";
    public static final String SESSION_ROLE = "loginRole";
    public static final String SESSION_CSRF_TOKEN = "csrfToken";
    public static final String SESSION_SAVED_REQUEST = "savedRequest";

    public static final String COOKIE_REMEMBERED_USERNAME = "rememberedUsername";
    public static final String COOKIE_PAGE_SIZE = "pageSize";
    public static final String CSRF_PARAMETER = "_csrf";
    public static final String CSRF_HEADER = "X-CSRF-Token";

    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final int MAX_PAGE_SIZE = 50;
    public static final int SESSION_TIMEOUT_MINUTES = 30;
    public static final int MAX_ITEM_IMAGES = 3;
    public static final long MAX_ITEM_IMAGE_BYTES = 2L * 1024 * 1024;
    public static final long MAX_AVATAR_BYTES = 1L * 1024 * 1024;
    public static final int AI_CANDIDATE_LIMIT = 20;

    public static final Set<String> CATEGORY_ACTIVE = Collections.unmodifiableSet(new HashSet<>(Arrays.asList("active")));
    public static final Set<String> CLAIM_STATUSES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            CLAIM_PENDING, CLAIM_APPROVED, CLAIM_REJECTED, CLAIM_CANCELED)));
    public static final Set<String> ITEM_STATUSES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            ITEM_PENDING, ITEM_PUBLISHED, ITEM_MATCHED, ITEM_CLAIMED, ITEM_COMPLETED, ITEM_CLOSED, ITEM_REJECTED)));

    private Constants() {
    }
}
