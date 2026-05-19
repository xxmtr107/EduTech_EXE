package com.edutech.attendance.domain.policy;

final class CidrMatcher {

    private CidrMatcher() {
    }

    static boolean isIpInRange(String ip, String cidr) {
        if (ip == null || ip.isBlank() || cidr == null || cidr.isBlank()) {
            return false;
        }
        try {
            String[] parts = cidr.split("/");
            String network = parts[0];
            int prefix = parts.length > 1 ? Integer.parseInt(parts[1]) : 32;
            long ipLong = ipv4ToLong(ip);
            long networkLong = ipv4ToLong(network);
            long mask = prefix == 0 ? 0 : (-1L << (32 - prefix)) & 0xFFFFFFFFL;
            return (ipLong & mask) == (networkLong & mask);
        } catch (Exception ex) {
            return false;
        }
    }

    private static long ipv4ToLong(String ip) {
        String[] octets = ip.split("\\.");
        if (octets.length != 4) {
            throw new IllegalArgumentException("Invalid IPv4");
        }
        long result = 0;
        for (String octet : octets) {
            result = (result << 8) + Integer.parseInt(octet);
        }
        return result & 0xFFFFFFFFL;
    }
}
