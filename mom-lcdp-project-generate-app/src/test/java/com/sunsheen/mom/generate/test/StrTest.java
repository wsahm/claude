/**
 *
 */
package com.sunsheen.mom.generate.test;

import org.junit.jupiter.api.Test;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @author zhengfan
 * @date 2023年11月8日
 */
public class StrTest {

	@Test
	public void lastIndexOf() {
		String code = "test.sds.cc.info";
		System.out.println(StrUtil.invertedIndexOf(code, "o", 1));
	}
	
    @Test
    public void sub1() {
        String pageComponentCode = "21212.21212_1.0.0";
        pageComponentCode = pageComponentCode.substring(0, pageComponentCode.indexOf("_"));
        System.out.println(pageComponentCode);
    }

    @Test
    public void replace() {
        String aaa = "";
        aaa = aaa.replaceAll("//", "");
        System.out.println(aaa);
    }


    @Test
    public void forEach() {
        int a = 65;
        int b = 0;
        for (int i = 0; i < 9; i++) {
            System.out.println(a);
            b += a;
            a += 30;
        }
        System.out.println(b);
    }

    @Test
    public void equals() {
        System.out.println("npm config set registry https://registry.npmmirror.com".equals("npm config set registry https://registry.npmmirror.com"));
        String str1 = " ";
        String str2 = " ";
        System.out.println(str1.equals(str2));
        System.out.println(str1.getBytes());
        System.out.println(str2.getBytes());
    }

    @Test
    public void sub() {
        String a = "11.11_22222";
        a = a.substring(3);
        System.out.println(a);
    }

    @Test
    public void substring() {
        String string = "CJ.S.0000.JHYX.ZYGL.0.0000.0000.D.MGLO.RTXP";
        System.out.println(string.substring(32, 38));
    }

    @Test
    public void strTransformMap() {
        String a = "{name=222, id=1, type=666, map={key=365, status=2}}";
        Map<String, String> map = convertStringToMap(a);
        System.out.println(map);
    }

    public static Map<String, String> convertStringToMap(String input) {
        Map<String, String> map = new LinkedHashMap<>();

        int start = 1; // start from index 1 to skip the opening '{'
        int end = input.length() - 1; // end at index length - 1 to skip the closing '}'

        while (start < end) {
            int equalIndex = input.indexOf('=', start);
            int commaIndex = input.indexOf(',', start);

            if (equalIndex < commaIndex || commaIndex == -1) {
                String key = input.substring(start, equalIndex).trim();
                if (input.charAt(equalIndex + 1) == '{') {
                    int endIndex = findClosingBracket(input, equalIndex + 1);
                    String innerMapStr = input.substring(equalIndex + 2, endIndex);
                    String innerKey = key;
                    String innerValue = input.substring(equalIndex + 1, endIndex + 1);
                    map.put(innerKey, innerValue);
                    start = endIndex + 2;
                } else {
                    int nextStart = input.indexOf('=', equalIndex + 1);
                    String value;
                    if (nextStart == -1) {
                        value = input.substring(equalIndex + 1, end).trim();
                        start = end;
                    } else {
                        value = input.substring(equalIndex + 1, commaIndex).trim();
                        start = commaIndex + 2;
                    }
                    map.put(key, value);
                }
            } else {
                start = commaIndex + 2;
            }
        }

        return map;
    }

    private static int findClosingBracket(String input, int startIndex) {
        int count = 1;
        for (int i = startIndex; i < input.length(); i++) {
            if (input.charAt(i) == '{') {
                count++;
            } else if (input.charAt(i) == '}') {
                count--;
                if (count == 0) {
                    return i;
                }
            }
        }
        return -1; // Invalid input or mismatched brackets
    }
}
