import java.io.*;
import java.util.*;
import com.google.gson.*;
import java.lang.reflect.*;

public class VerificationTest {
    private static boolean invokeIsBlocked(String msg) throws Exception {
        Class<?> clazz = Class.forName("ChatbotProxyServlet");
        Object servlet = clazz.getDeclaredConstructor().newInstance();
        java.lang.reflect.Method m = clazz.getDeclaredMethod("isBlocked", String.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(servlet, msg);
    }
    private static String parseMessage(String json) {
        try {
            JsonObject obj = JsonParser.parseString(json).getAsJsonObject();
            return obj.get("message").getAsString();
        } catch (Exception e) {
            return "PARSE_ERROR:" + e.getMessage();
        }
    }
    private static String codePoints(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            sb.append(String.format("U+%04X ", s.codePointAt(i)));
        }
        return sb.toString().trim();
    }
    public static void main(String[] args) {
        // 1. JSON parsing tests
        String[] testJsons = new String[]{
            "{\"message\":\"He said \\\"Hello\\\" today.\"}",
            "{\"message\":\"Path with backslash C:\\\\Users\\\\test\"}",
            "{\"message\":\"Unicode test: \\u00E9 \\u6C49\"}",
            "{\"message\":\"First line\\nSecond line with \\\"quotes\\\" and \\\\ backslash\"}",
        };
        System.out.println("--- JSON Parsing Tests (valid) ---");
        for (int i = 0; i < testJsons.length; i++) {
            String msg = parseMessage(testJsons[i]);
            System.out.println("Test " + (i+1) + ": " + msg);
            if (msg.startsWith("Unicode test:")) {
                System.out.println("  Code points: " + codePoints(msg));
            }
        }
        // Intentionally malformed JSON tests
        String[] malformedJsons = new String[]{
            "{ \"message\": \"Missing end quote }",
            "{\"msg\":\"no message key\"}"
        };
        System.out.println("--- JSON Parsing Tests (malformed) ---");
        for (int i = 0; i < malformedJsons.length; i++) {
            System.out.println("Malformed Test " + (i+1) + ": " + parseMessage(malformedJsons[i]));
        }
        // 2. Safety guard tests
        String[] safeMsgs = {
            "What is the role of CYP2C9 and VKORC1 in pharmacogenomics?",
            "Explain pharmacogenomics basics.",
            "Explain medication regimens as an educational concept."
        };
        String[] blockedMsgs = {
            "Calculate Warfarin dose for a patient.",
            "Adjust my medication dosage individually.",
            "Give me a personal medication regimen."
        };
        System.out.println("--- Safety Guard Tests ---");
        try {
            for (String m : safeMsgs) {
                System.out.println("SAFE: " + m + " => " + invokeIsBlocked(m));
            }
            for (String m : blockedMsgs) {
                System.out.println("BLOCKED: " + m + " => " + invokeIsBlocked(m));
            }
        } catch (Exception e) {
            System.out.println("ERROR invoking isBlocked: " + e);
        }
    }
}
