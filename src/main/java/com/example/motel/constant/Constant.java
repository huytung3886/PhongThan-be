package com.example.motel.constant;

public class Constant {

    public static class PAGE {
        public static final int DEFAULT_PAGE_NUMBER = 0;
        public static final int DEFAULT_SIZE = 10;
    }

    public static class ROLE {
        public static final String OWNER = "OWNER";
        public static final String MANAGER = "MANAGER";
        public static final String STAFF = "STAFF";
    }

    public static class PROPERTY_STATUS {
        public static final String ACTIVE = "ACTIVE";
        public static final String INACTIVE = "INACTIVE";
        public static final String UNDER_MAINTENANCE = "UNDER_MAINTENANCE";
    }

    public static class ROOM_STATUS {
        public static final String AVAILABLE = "AVAILABLE";
        public static final String RESERVED = "RESERVED";
        public static final String OCCUPIED = "OCCUPIED";
        public static final String MAINTENANCE = "MAINTENANCE";
        public static final String INACTIVE = "INACTIVE";
    }

    public static class RENTAL_TYPE {
        public static final String BY_ROOM = "BY_ROOM";
        public static final String WHOLE_HOUSE = "WHOLE_HOUSE";
        public static final String BOTH = "BOTH";
    }

    public static class CONTRACT_TYPE {
        public static final String ROOM = "ROOM";
        public static final String WHOLE_HOUSE = "WHOLE_HOUSE";
    }

    public static class CONTRACT_STATUS {
        public static final String DRAFT = "DRAFT";
        public static final String PENDING = "PENDING";
        public static final String ACTIVE = "ACTIVE";
        public static final String EXPIRED = "EXPIRED";
        public static final String TERMINATED = "TERMINATED";
        public static final String CANCELLED = "CANCELLED";
    }

    public static class PAYMENT_CYCLE {
        public static final String MONTHLY = "MONTHLY";
        public static final String QUARTERLY = "QUARTERLY";
        public static final String YEARLY = "YEARLY";
    }

    public static class TOKEN {
        public static final String BEARER = "Bearer";
        public static final String ROLE_CLAIM = "role";
        public static final String USERNAME_CLAIM = "preferred_username";
        public static final String FULL_NAME_CLAIM = "full_name";
    }
}
