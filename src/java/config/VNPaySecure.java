package config;

import jakarta.servlet.http.HttpServletRequest;
import java.util.*;

public class VNPaySecure {

    public static boolean verifyReturnUrl(HttpServletRequest request, String secureHash) {

        try {

            Map<String, String[]> params = request.getParameterMap();

            Map<String, String> fields = new HashMap<>();

            for (String key : params.keySet()) {

                String value = params.get(key)[0];

                if (value != null
                        && value.length() > 0
                        && !key.equals("vnp_SecureHash")
                        && !key.equals("vnp_SecureHashType")) {

                    fields.put(key, value);
                }
            }

            List<String> keys = new ArrayList<>(fields.keySet());
            Collections.sort(keys);

            StringBuilder hashData = new StringBuilder();

            for (int i = 0; i < keys.size(); i++) {
                String k = keys.get(i);
                String v = fields.get(k);

                hashData.append(k)
                        .append("=")
                        .append(java.net.URLEncoder.encode(v, java.nio.charset.StandardCharsets.UTF_8));

                if (i < keys.size() - 1) {
                    hashData.append("&");
                }
            }

            String calculated = VNPayConfig.hmacSHA512(
                    VNPayConfig.vnp_HashSecret,
                    hashData.toString()
            );

            System.out.println("HASHDATA: " + hashData);
            System.out.println("CALC: " + calculated);
            System.out.println("GIVEN: " + secureHash);

            return calculated.equalsIgnoreCase(secureHash);

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
}
