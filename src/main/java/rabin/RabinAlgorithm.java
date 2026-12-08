package rabin; // نفس الحزمة حقت باقي الملفات

import java.math.BigInteger; // كلاس للأعداد الكبيرة (يدعم modPow وisProbablePrime)
import java.util.ArrayList;  // قائمة قابلة للتوسع نخزن فيها الخطوات
import java.util.List;       // الواجهة العامة للقوائم

/**
 * نظام Rabin للتشفير (نسخة تعليمية بأرقام صغيرة).
 *  - المفتاح العام  : n = p * q
 *  - المفتاح الخاص  : (p, q) عددان أوليان، كل واحد منهم ≡ 3 (mod 4)
 *  - التشفير        : C = M^2 mod n
 *  - فك التشفير     : نطلع أربعة جذور تربيعية لـ C، وواحد منها هو M الأصلية
 */
public class RabinAlgorithm { // الكلاس اللي فيه كل الحسابات (بدون واجهة)

    private static final BigInteger TWO = BigInteger.TWO;                 // الرقم 2 كـ BigInteger
    private static final BigInteger FOUR = BigInteger.valueOf(4);         // الرقم 4
    private static final BigInteger THREE = BigInteger.valueOf(3);        // الرقم 3

    // ---------- التحقق من المدخلات ----------

    /** يرجع نص الخطأ لو (p, q) غير صالحين، أو null لو كل شيء تمام. */
    public static String validateKeys(BigInteger p, BigInteger q) { // يفحص الرقمين
        if (p.compareTo(TWO) <= 0) return "p must be greater than 2";      // نرفض الأرقام الصغيرة أو السالبة
        if (q.compareTo(TWO) <= 0) return "q must be greater than 2";      // نفس الشرط لـ q
        if (!p.isProbablePrime(40)) return "p must be prime";              // اختبار أولية احتمالي (دقة عالية)
        if (!q.isProbablePrime(40)) return "q must be prime";              // نفس الاختبار لـ q
        if (!p.mod(FOUR).equals(THREE)) return "p must satisfy p ≡ 3 (mod 4)"; // شرط Rabin: باقي القسمة على 4 يساوي 3
        if (!q.mod(FOUR).equals(THREE)) return "q must satisfy q ≡ 3 (mod 4)"; // نفس الشرط لـ q
        if (p.equals(q)) return "p and q must be different";               // لازم يكونون مختلفين
        return null; // null يعني ما فيه أخطاء
    }

    // ---------- توليد المفاتيح ----------

    /** يرجع خطوات توليد المفاتيح لعرضها في الواجهة. */
    public static List<Step> keyGeneration(BigInteger p, BigInteger q) { // يبني قائمة الخطوات
        List<Step> s = new ArrayList<>(); // قائمة فاضية نضيف لها الخطوات
        s.add(new Step("Check p", "p is prime and p mod 4 = 3",           // خطوة: فحص p
                p + " mod 4 = " + p.mod(FOUR)));                           // نعرض باقي قسمة p على 4
        s.add(new Step("Check q", "q is prime and q mod 4 = 3",           // خطوة: فحص q
                q + " mod 4 = " + q.mod(FOUR)));                           // نعرض باقي قسمة q على 4
        s.add(new Step("Public key n", "n = p × q",                        // خطوة: حساب n
                p + " × " + q + " = " + p.multiply(q)));                   // نعرض الضرب ونتيجته
        s.add(new Step("Private key", "(p, q)", "(" + p + ", " + q + ")")); // خطوة: المفتاح الخاص
        return s; // نرجع القائمة للواجهة
    }

    // ---------- التشفير ----------

    /** C = M² mod n */
    public static BigInteger encrypt(BigInteger m, BigInteger n) { // دالة التشفير
        return m.multiply(m).mod(n); // نربّع الرسالة ونأخذ الباقي على n
    }

    /** خطوات التشفير للعرض. */
    public static List<Step> encryptionSteps(BigInteger m, BigInteger n) { // يبني خطوات التشفير
        List<Step> s = new ArrayList<>();      // قائمة الخطوات
        BigInteger c = encrypt(m, n);          // نحسب النص المشفر
        s.add(new Step("Check message", "0 ≤ M < n", m + " < " + n)); // خطوة: التأكد إن M أصغر من n
        s.add(new Step("Square M", "M²", m + "² = " + m.multiply(m))); // خطوة: تربيع M
        s.add(new Step("Reduce mod n", "C = M² mod n",                // خطوة: أخذ الباقي على n
                m.multiply(m) + " mod " + n + " = " + c));             // نعرض العملية ونتيجتها
        return s; // نرجع الخطوات
    }

    // ---------- فك التشفير ----------

    /** نتيجة فك التشفير: خطوات الشرح + الجذور الأربعة. */
    public record Decryption(List<Step> steps, BigInteger[] roots) { } // نجمع الخطوات والجذور في كائن واحد

    public static Decryption decrypt(BigInteger c, BigInteger p, BigInteger q) { // دالة فك التشفير
        BigInteger n = p.multiply(q);       // نحسب n من المفتاح الخاص
        List<Step> s = new ArrayList<>();   // قائمة الخطوات

        // 1) الجذر التربيعي modulo كل عدد أولي (يشتغل لأن p و q ≡ 3 mod 4)
        BigInteger ep = p.add(BigInteger.ONE).divide(FOUR); // الأس (p+1)/4
        BigInteger eq = q.add(BigInteger.ONE).divide(FOUR); // الأس (q+1)/4
        BigInteger mp = c.modPow(ep, p);    // mp = C^((p+1)/4) mod p
        BigInteger mq = c.modPow(eq, q);    // mq = C^((q+1)/4) mod q
        s.add(new Step("Root mod p", "mp = C^((p+1)/4) mod p",            // خطوة: جذر mod p
                c + "^" + ep + " mod " + p + " = " + mp));
        s.add(new Step("Root mod q", "mq = C^((q+1)/4) mod q",            // خطوة: جذر mod q
                c + "^" + eq + " mod " + q + " = " + mq));

        // 2) خوارزمية إقليدس الموسعة: نبي yp و yq بحيث yp*p + yq*q = 1
        BigInteger[] eg = extendedGcd(p, q);  // نرجع {gcd, x, y}
        BigInteger yp = eg[1], yq = eg[2];    // نأخذ المعاملين x و y
        s.add(new Step("Extended Euclid", "yp·p + yq·q = 1",             // خطوة: إقليدس الموسع
                yp + "·" + p + " + " + yq + "·" + q + " = "
                        + yp.multiply(p).add(yq.multiply(q))));           // نتأكد إن المجموع = 1

        // 3) نظرية الباقي الصينية (CRT) نجمع الجذرين ونطلع الجذور الأربعة
        BigInteger a = yp.multiply(p).multiply(mq);      // الحد الأول yp·p·mq
        BigInteger b = yq.multiply(q).multiply(mp);      // الحد الثاني yq·q·mp
        BigInteger r1 = a.add(b).mod(n);                 // الجذر الأول r
        BigInteger r2 = n.subtract(r1).mod(n);           // الجذر الثاني -r
        BigInteger r3 = a.subtract(b).mod(n);            // الجذر الثالث s
        BigInteger r4 = n.subtract(r3).mod(n);           // الجذر الرابع -s
        s.add(new Step("CRT: root r", "r = (yp·p·mq + yq·q·mp) mod n", r1.toString())); // عرض r
        s.add(new Step("CRT: root −r", "−r mod n = n − r", r2.toString()));            // عرض -r
        s.add(new Step("CRT: root s", "s = (yp·p·mq − yq·q·mp) mod n", r3.toString())); // عرض s
        s.add(new Step("CRT: root −s", "−s mod n = n − s", r4.toString()));            // عرض -s
        return new Decryption(s, new BigInteger[]{r1, r2, r3, r4}); // نرجع الخطوات والجذور الأربعة
    }

    /** إقليدس الموسع: يرجع {gcd, x, y} بحيث x*a + y*b = gcd. */
    static BigInteger[] extendedGcd(BigInteger a, BigInteger b) { // دالة تكرارية (recursive)
        if (b.signum() == 0) return new BigInteger[]{a, BigInteger.ONE, BigInteger.ZERO}; // الحالة الأساسية: b = 0
        BigInteger[] r = extendedGcd(b, a.mod(b)); // نستدعي نفس الدالة بقيم أصغر
        return new BigInteger[]{r[0], r[2], r[1].subtract(a.divide(b).multiply(r[2]))}; // نحسب المعاملات الجديدة
    }

    // ---------- دوال مساعدة لأزرار Rand و Auto Demo ----------

    private static final int[] SMALL = {7, 11, 19, 23, 31, 43, 47, 59, 67, 71, 79, 83, 103, 107, 127, 131}; // أعداد أولية صغيرة كلها ≡ 3 mod 4

    public static BigInteger[] randomPrimes() { // يختار عددين أوليين مختلفين عشوائيًا
        java.util.Random rnd = new java.util.Random(); // مولد أرقام عشوائية
        int i = rnd.nextInt(SMALL.length), j;           // نختار فهرس أول، ونعرّف الثاني
        do { j = rnd.nextInt(SMALL.length); } while (j == i); // نعيد الاختيار لين يختلف الفهرس الثاني
        return new BigInteger[]{BigInteger.valueOf(SMALL[i]), BigInteger.valueOf(SMALL[j])}; // نرجع {p, q}
    }

    public static BigInteger randomMessage(BigInteger n) { // يولّد رسالة عشوائية أصغر من n
        return new BigInteger(n.bitLength() - 1, new java.util.Random()) // رقم عشوائي بعدد بتات أقل من n
                .max(BigInteger.TWO).mod(n); // نتأكد إنه على الأقل 2 وأصغر من n
    }
}
