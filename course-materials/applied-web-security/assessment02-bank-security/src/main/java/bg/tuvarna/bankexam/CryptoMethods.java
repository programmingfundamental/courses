package bg.tuvarna.bankexam;

import java.nio.charset.StandardCharsets;
import java.math.BigInteger;
import java.util.*;
import java.util.stream.Collectors;

public final class CryptoMethods {
    private CryptoMethods() {}
    public static final List<String> FACULTIES = List.of("23621801","23621813","23621814","23621815","23621816","23621818","23621819","23621820","23621822","23621823","23621825","23621826","23621827","23621828","23621829","23621832","23621835","23621843","23621845","23621846","23621848","22621833");
    public enum Method {
        CAESAR("Цезар +3", "Учебен шифър: латинските букви са изместени с 3; цифрите се запазват."),
        ROT13("ROT13", "Учебен шифър: латинските букви са изместени с 13; цифрите се запазват."),
        ATBASH("Атбаш", "Учебен шифър: A↔Z, B↔Y и т.н.; цифрите се запазват."),
        REVERSE("Обратен ред", "Учебно преобразуване: всички знаци са в обратен ред."),
        BASE64("Base64", "Кодиране: букви, цифри, + и /; възможно допълване с = в края."),
        HEX("Hex / UTF-8", "Кодиране: по две шестнадесетични цифри за всеки байт, без разделители."),
        BINARY("Двоичен ASCII", "Кодиране: групи от 8 нули и единици, разделени с интервал."),
        DECIMAL("Десетичен ASCII", "Кодиране: трицифрени ASCII кодове, разделени с интервал.");
        private final String label, clue;
        Method(String label,String clue) { this.label=label; this.clue=clue; }
        public String getCode() { return name(); }
        public String getLabel() { return label; }
        public String getClue() { return clue; }
        public String getExample() { return encode(this,"ABC12"); }
    }
    private static String shift(String text,int offset) {
        StringBuilder out=new StringBuilder();
        for(char c:text.toCharArray()) out.append(c>='A'&&c<='Z'?(char)('A'+Math.floorMod(c-'A'+offset,26)):c);
        return out.toString();
    }
    private static String atbash(String text) {
        StringBuilder out=new StringBuilder();
        for(char c:text.toCharArray()) out.append(c>='A'&&c<='Z'?(char)('Z'-(c-'A')):c);
        return out.toString();
    }
    public static String encode(Method method,String plain) {
        return switch(method) {
            case CAESAR -> shift(plain,3);
            case ROT13 -> shift(plain,13);
            case ATBASH -> atbash(plain);
            case REVERSE -> new StringBuilder(plain).reverse().toString();
            case BASE64 -> Base64.getEncoder().encodeToString(plain.getBytes(StandardCharsets.UTF_8));
            case HEX -> HexFormat.of().withUpperCase().formatHex(plain.getBytes(StandardCharsets.UTF_8));
            case BINARY -> plain.chars().mapToObj(c->String.format("%8s",Integer.toBinaryString(c)).replace(' ','0')).collect(Collectors.joining(" "));
            case DECIMAL -> plain.chars().mapToObj(c->String.format(Locale.ROOT,"%03d",c)).collect(Collectors.joining(" "));
        };
    }
    public static String decode(Method method,String encoded) {
        String text=encoded.trim();
        return switch(method) {
            case CAESAR -> shift(text,-3);
            case ROT13 -> shift(text,13);
            case ATBASH -> atbash(text);
            case REVERSE -> new StringBuilder(text).reverse().toString();
            case BASE64 -> new String(Base64.getDecoder().decode(text),StandardCharsets.UTF_8);
            case HEX -> new String(HexFormat.of().parseHex(text),StandardCharsets.UTF_8);
            case BINARY, DECIMAL -> {
                String[] parts=text.split("\\s+"); StringBuilder result=new StringBuilder();
                for(String part:parts) {
                    if(!part.matches(method==Method.BINARY?"[01]{8}":"[0-9]{3}")) throw new IllegalArgumentException();
                    int c=Integer.parseInt(part,method==Method.BINARY?2:10);
                    if(c<32 || c>126) throw new IllegalArgumentException();
                    result.append((char)c);
                }
                yield result.toString();
            }
        };
    }
    public static String iban(int number) {
        String bban="LABS000000"+String.format(Locale.ROOT,"%08d",number);
        String check=bban+"BG00"; StringBuilder digits=new StringBuilder();
        for(char c:check.toCharArray()) digits.append(c>='A'&&c<='Z'?Integer.toString(c-'A'+10):Character.toString(c));
        int remainder=new BigInteger(digits.toString()).mod(BigInteger.valueOf(97)).intValue();
        return "BG"+String.format(Locale.ROOT,"%02d",98-remainder)+bban;
    }
    public static String targetEgn(String faculty) { return "999999"+faculty.substring(4); }
    public static Method targetMethod(String faculty) { return Method.values()[FACULTIES.indexOf(faculty)%8]; }
    public static String targetIban(String faculty) { return iban(101+FACULTIES.indexOf(faculty)); }
}
