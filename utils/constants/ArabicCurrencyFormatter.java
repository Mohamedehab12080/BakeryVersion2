
package bakery.utils.constants;

public class ArabicCurrencyFormatter {
    public static String formatCurrency(double amount) {
        int pounds = (int) amount;
        int piastres = (int) Math.round((amount - pounds) * 100);

        String poundsInWords = ArabicNumberToWords.convertNumberToArabicWords(pounds);
        String piastresInWords = ArabicNumberToWords.convertNumberToArabicWords(piastres);

        String result = poundsInWords;
        if (pounds == 1) {
            result += " جنيه";
        } else if (pounds == 2) {
            result += " جنيهان";
        } else if (pounds >= 3 && pounds <= 10) {
            result += " جنيهات";
        } else {
            result += " جنيهاً";
        }

        if (piastres > 0) {
            result += " و" + piastresInWords;
            if (piastres == 1) {
                result += " قرش";
            } else if (piastres == 2) {
                result += " قرشان";
            } else if (piastres >= 3 && piastres <= 10) {
                result += " قروش";
            } else {
                result += " قرشاً";
            }
        }

        return result + " فقط";
    }
}