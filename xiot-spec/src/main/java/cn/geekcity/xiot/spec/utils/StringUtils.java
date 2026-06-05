package cn.geekcity.xiot.spec.utils;

import java.io.File;
import java.util.Collection;
import java.util.Iterator;
import java.util.StringTokenizer;

public class StringUtils {


    public static String[] splitString(String var0, String var1) {
        StringTokenizer var2 = new StringTokenizer(var0, var1);
        String[] var3 = new String[var2.countTokens()];

        for (int var4 = 0; var4 < var3.length; ++var4) {
            var3[var4] = var2.nextToken();
        }

        return var3;
    }

    public static String trimWhitespace(String var0) {
        if (var0 == null) {
            return null;
        } else {
            StringBuilder var1 = new StringBuilder();

            for (int var2 = 0; var2 < var0.length(); ++var2) {
                char var3 = var0.charAt(var2);
                if (var3 != '\n' && var3 != '\f' && var3 != '\r' && var3 != '\t') {
                    var1.append(var3);
                }
            }

            return var1.toString().trim();
        }
    }

    public static String join(Collection<?> var0, String var1) {
        StringBuilder var2 = new StringBuilder();

        for (Iterator<?> var3 = var0.iterator(); var3.hasNext(); var2.append(var3.next().toString())) {
            if (var2.length() != 0) {
                var2.append(var1);
            }
        }

        return var2.toString();
    }

    public static String replaceSeparators(String var0) {
        return var0.replace('/', '.').replace(File.separatorChar, '.');
    }
}
