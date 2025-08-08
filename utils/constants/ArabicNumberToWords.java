
package bakery.utils.constants;

public class ArabicNumberToWords {
    private static final String[] units = {"", "واحد", "اثنان", "ثلاثة", "أربعة", "خمسة", "ستة", "سبعة", "ثمانية", "تسعة"};
    private static final String[] tens = {"", "عشرة", "عشرون", "ثلاثون", "أربعون", "خمسون", "ستون", "سبعون", "ثمانون", "تسعون"};
    private static final String[] teens = {"عشرة", "أحد عشر", "اثنا عشر", "ثلاثة عشر", "أربعة عشر", "خمسة عشر", "ستة عشر", "سبعة عشر", "ثمانية عشر", "تسعة عشر"};

    public static String convertNumberToArabicWords(int number) {
        if (number == 0) {
            return "صفر";
        }
        return convert(number);
    }

    private static String convert(int number) {
        if (number < 10) {
            return units[number];
        } else if (number < 20) {
            return teens[number - 10];
        } else if (number < 100) {
            int unit = number % 10;
            int ten = number / 10;
            if (unit == 0) {
                return tens[ten];
            } else {
                return units[unit] + " و" + tens[ten];
            }
        } else if (number < 1000) {
            int remainder = number % 100;
            int hundred = number / 100;
            String hundredStr = (hundred == 2) ? "مائتان" : (hundred == 1) ? "مائة" : units[hundred] + " مائة";
            if (remainder == 0) {
                return hundredStr;
            } else {
                return hundredStr + " و" + convert(remainder);
            }
        } else if (number < 1000000) {
            int remainder = number % 1000;
            int thousand = number / 1000;
            String thousandStr = convert(thousand) + (thousand == 1 ? " ألف" : " ألف");
            if (remainder == 0) {
                return thousandStr;
            } else {
                return thousandStr + " و" + convert(remainder);
            }
        }
        return "عدد كبير";
    }
}
