package com.edutech.exam.domain.policy;

public final class CidrMatcher {

    private CidrMatcher() {
    }

    public static boolean isIpInRange(String clientIp, String cidrOrSingleIp) {
        if (clientIp == null || cidrOrSingleIp == null) {
            return false;
        }
        if (!cidrOrSingleIp.contains("/")) {
            return clientIp.equals(cidrOrSingleIp);
        }
        String[] parts = cidrOrSingleIp.split("/");
        if (parts.length != 2) {
            return false;
        }
        try {
            int prefix = Integer.parseInt(parts[1]);
            long ip = ipv4ToLong(clientIp);
            long network = ipv4ToLong(parts[0]);
            long mask = prefix == 0 ? 0 : (-1L << (32 - prefix)) & 0xFFFFFFFFL;
            return (ip & mask) == (network & mask);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static long ipv4ToLong(String ip) {
        String[] octets = ip.split("\\.");
        if (octets.length != 4) {
            throw new IllegalArgumentException("Invalid IPv4: " + ip);
        }
        long value = 0;
        for (String octet : octets) {
            int part = Integer.parseInt(octet);
            if (part < 0 || part > 255) {
                throw new IllegalArgumentException("Invalid IPv4 octet: " + octet);
            }
            value = (value << 8) + part;
        }
        return value;
    }
}
