package com.fabbid.identity.common.util;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
public final class RegistrationRules {
  private RegistrationRules() {}
  public static boolean password(String p) { return p != null && p.codePointCount(0,p.length()) >= 12 && p.getBytes(StandardCharsets.UTF_8).length <= 72 && p.matches("(?s).*[0-9].*") && p.matches("(?s).*[^\\p{L}\\p{N}\\s].*"); }
  public static boolean gst(String input) {
    if(input==null) return false;
    String s=input.toUpperCase(Locale.ROOT);
    if(!s.matches("(0[1-9]|[12][0-9]|3[0-8]|97|99)[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]")) return false;
    String chars="0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ"; int sum=0;
    for(int i=0;i<14;i++){ int x=chars.indexOf(s.charAt(i))*(i%2==0?1:2); sum+=x/36+x%36; }
    return chars.charAt((36-sum%36)%36)==s.charAt(14);
  }
  public static boolean registration(String input) { if(input==null)return false; String s=input.toUpperCase(Locale.ROOT); return s.matches("[A-Z]{3}-[0-9]{4}") || (s.matches("[LU][0-9]{5}[A-Z]{2}[0-9]{4}[A-Z]{3}[0-9]{6}") && Integer.parseInt(s.substring(8,12)) <= java.time.Year.now().getValue() && Integer.parseInt(s.substring(8,12)) >= 1800); }
}
