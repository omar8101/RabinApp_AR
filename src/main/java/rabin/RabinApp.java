package rabin; // نفس الحزمة حقت باقي الملفات

import javafx.application.Application; // الكلاس الأساسي لأي تطبيق JavaFX
import javafx.geometry.Insets;          // لتحديد الهوامش (padding)
import javafx.geometry.Pos;             // لتحديد المحاذاة (يمين/وسط/يسار)
import javafx.scene.Scene;              // المشهد: كل اللي يظهر داخل النافذة
import javafx.scene.control.*;          // عناصر التحكم: Button, Label, TextField, ScrollPane
import javafx.scene.layout.*;           // الحاويات: VBox, HBox, FlowPane, BorderPane
import javafx.stage.Stage;              // النافذة الرئيسية

import java.math.BigInteger; // للأعداد الكبيرة
import java.util.List;       // للقوائم

public class RabinApp extends Application { // كلاس الواجهة، يرث من Application

    // ---------- ثوابت التنسيق (CSS داخل الكود) ----------
    private static final String MONO = "-fx-font-family: 'Monospaced';"; // خط أحادي المسافة للأرقام
    private static final String CARD =                                    // تنسيق البطاقة البيضاء
            "-fx-background-color: white; -fx-background-radius: 14; -fx-padding: 14;" // خلفية بيضاء وزوايا دائرية
            + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.12), 8, 0, 0, 2);";       // ظل خفيف
    private static final String BTN_BLUE =                                // تنسيق الزر الأزرق
            "-fx-background-color: #263b8c; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8;";
    private static final String BTN_GREEN =                               // تنسيق الزر الأخضر
            "-fx-background-color: #d9f0e4; -fx-text-fill: #1b6b45; -fx-font-weight: bold; -fx-background-radius: 8;";

    // ---------- المتغيرات اللي تخزن حالة البرنامج ----------
    private BigInteger p, q, n, m, c; // p,q المفتاح الخاص | n المفتاح العام | m الرسالة | c النص المشفر

    // ---------- عناصر الواجهة ----------
    private final TextField pField = new TextField("23"); // حقل إدخال p (القيمة الافتراضية 23)
    private final TextField qField = new TextField("11"); // حقل إدخال q (القيمة الافتراضية 11)
    private final TextField mField = new TextField("20"); // حقل إدخال الرسالة M
    private final Label nLabel = new Label("n = ?");      // يعرض المفتاح العام والخاص
    private final Label errLabel = new Label();            // يعرض رسائل الخطأ
    private final VBox keySteps = new VBox(6);             // حاوية بطاقات خطوات توليد المفاتيح
    private final VBox encSteps = new VBox(6);             // حاوية بطاقات خطوات التشفير
    private final VBox decSteps = new VBox(6);             // حاوية بطاقات خطوات فك التشفير
    private final Label cLabel = new Label();              // يعرض النص المشفر C
    private final FlowPane rootsPane = new FlowPane(8, 8); // يعرض الجذور الأربعة جنب بعض
    private final Label noteLabel = new Label();           // ملاحظة تحت الجذور
    private Button encryptBtn, decryptBtn;                 // زر التشفير وزر فك التشفير

    @Override // نعيد كتابة start لأنها الدالة اللي يستدعيها JavaFX عند التشغيل
    public void start(Stage stage) { // stage هي النافذة الرئيسية
        Label title = new Label("Rabin Cryptosystem"); // عنوان الشريط العلوي
        title.setStyle("-fx-text-fill: white; -fx-font-size: 20; -fx-font-weight: bold;"); // لون أبيض وخط عريض
        Button reset = new Button("↻ Reset");           // زر إعادة التعيين
        reset.setStyle("-fx-background-color: rgba(255,255,255,0.2); -fx-text-fill: white;"); // شفاف شوي
        reset.setOnAction(e -> resetAll());             // عند الضغط نستدعي resetAll
        Region sp = new Region();                       // عنصر فاضي نستخدمه كفراغ مرن
        HBox.setHgrow(sp, Priority.ALWAYS);             // يتمدد ويدفع الزر لأقصى اليمين
        HBox header = new HBox(title, sp, reset);       // الشريط العلوي: عنوان + فراغ + زر
        header.setAlignment(Pos.CENTER_LEFT);           // محاذاة العناصر وسط عمودي
        header.setStyle("-fx-background-color: #263b8c; -fx-padding: 14 18;"); // خلفية زرقاء

        VBox content = new VBox(14, keyCard(), encCard(), decCard()); // البطاقات الثلاث فوق بعض
        content.setPadding(new Insets(14));             // هامش داخلي حول المحتوى
        content.setStyle("-fx-background-color: #f1f3f9;"); // خلفية رمادية فاتحة
        ScrollPane scroll = new ScrollPane(content);    // نضيف تمرير لو المحتوى أطول من النافذة
        scroll.setFitToWidth(true);                     // يملأ عرض النافذة
        scroll.setStyle("-fx-background: #f1f3f9;");    // نفس لون الخلفية

        BorderPane root = new BorderPane(scroll);       // الحاوية الرئيسية: المحتوى بالوسط
        root.setTop(header);                            // الشريط العلوي فوق
        stage.setScene(new Scene(root, 520, 820));      // المشهد بعرض 520 وارتفاع 820
        stage.setTitle("Rabin Cryptosystem");           // عنوان النافذة
        stage.show();                                   // نعرض النافذة
        setEnabled(false, false);                       // نقفل زري التشفير وفك التشفير لين تتولد المفاتيح
    }

    // ------------------------------------------------------------ بناء البطاقات

    private VBox keyCard() { // بطاقة 1: توليد المفاتيح
        Label h = heading("1. Key Generation");         // عنوان البطاقة
        Label sub = small("Choose primes p, q with p ≡ q ≡ 3 (mod 4).  Public: n = p·q   Private: (p, q)"); // وصف صغير
        Button auto = new Button("✨ Auto Demo");        // زر العرض التلقائي
        auto.setStyle(BTN_GREEN);                       // لون أخضر
        auto.setOnAction(e -> autoDemo());              // عند الضغط نشغل العرض التلقائي
        Region sp = new Region();                       // فراغ مرن
        HBox.setHgrow(sp, Priority.ALWAYS);             // يدفع الزر لليمين
        HBox top = new HBox(h, sp, auto);               // سطر: عنوان + فراغ + زر
        top.setAlignment(Pos.CENTER_LEFT);              // محاذاة عمودية بالوسط

        pField.setPromptText("Prime p");                // نص تلميح داخل الحقل
        qField.setPromptText("Prime q");                // نص تلميح داخل الحقل
        pField.setStyle(MONO);                          // خط أحادي للأرقام
        qField.setStyle(MONO);                          // نفس الشيء
        HBox fields = new HBox(10, labeled("Prime (p)", pField), labeled("Prime (q)", qField)); // الحقلين جنب بعض

        nLabel.setStyle(MONO + "-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: #263b8c;"); // تنسيق نص المفاتيح
        errLabel.setStyle("-fx-text-fill: #c0392b;");   // أحمر لرسائل الخطأ

        Button gen = new Button("Generate Keys");       // زر توليد المفاتيح
        gen.setStyle(BTN_BLUE);                         // أزرق
        gen.setMaxWidth(Double.MAX_VALUE);              // يمتد بعرض البطاقة
        gen.setOnAction(e -> generateKeys());           // عند الضغط نولد المفاتيح

        VBox box = new VBox(10, top, sub, fields, gen, errLabel, nLabel, keySteps); // ترتيب العناصر عموديًا
        box.setStyle(CARD);                             // نطبق شكل البطاقة
        return box;                                     // نرجع البطاقة
    }

    private VBox encCard() { // بطاقة 2: التشفير
        Label h = heading("2. Encryption");             // العنوان
        Label sub = small("C = M² mod n   (uses only the public key n)"); // الوصف
        mField.setStyle(MONO);                          // خط أحادي
        Button rnd = new Button("🎲 Rand");              // زر رسالة عشوائية
        rnd.setOnAction(e -> {                          // عند الضغط:
            if (n != null) mField.setText(RabinAlgorithm.randomMessage(n).toString()); // نولد رسالة أصغر من n
        });
        HBox mrow = new HBox(8, labeled("Plaintext (M < n)", mField), rnd); // الحقل + زر Rand
        mrow.setAlignment(Pos.BOTTOM_LEFT);             // محاذاة للأسفل عشان الزر يوازي الحقل

        encryptBtn = new Button("ENCRYPT  (C = M² mod n)"); // زر التشفير
        encryptBtn.setStyle(BTN_BLUE);                  // أزرق
        encryptBtn.setMaxWidth(Double.MAX_VALUE);       // بعرض البطاقة
        encryptBtn.setOnAction(e -> encrypt());         // عند الضغط نشفر

        cLabel.setStyle(MONO + "-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: #1b6b45;"); // نص النتيجة أخضر
        VBox box = new VBox(10, h, sub, mrow, encryptBtn, encSteps, cLabel); // ترتيب العناصر
        box.setStyle(CARD);                             // شكل البطاقة
        return box;                                     // نرجعها
    }

    private VBox decCard() { // بطاقة 3: فك التشفير
        Label h = heading("3. Decryption");             // العنوان
        Label sub = small("Uses the private key (p, q). Produces FOUR square roots of C."); // الوصف
        decryptBtn = new Button("DECRYPT  (find √C mod n)"); // زر فك التشفير
        decryptBtn.setStyle(BTN_BLUE);                  // أزرق
        decryptBtn.setMaxWidth(Double.MAX_VALUE);       // بعرض البطاقة
        decryptBtn.setOnAction(e -> decrypt());         // عند الضغط نفك التشفير

        noteLabel.setWrapText(true);                    // يلف النص على أكثر من سطر
        noteLabel.setStyle("-fx-text-fill: #555;");     // رمادي غامق
        VBox box = new VBox(10, h, sub, decryptBtn, decSteps, small("The four roots:"), rootsPane, noteLabel); // ترتيب العناصر
        box.setStyle(CARD);                             // شكل البطاقة
        return box;                                     // نرجعها
    }

    // ------------------------------------------------------------ الأزرار (الإجراءات)

    private void generateKeys() { // يُستدعى عند الضغط على Generate Keys
        clearFrom(1);               // نمسح كل النتائج القديمة
        errLabel.setText("");       // نمسح رسالة الخطأ
        try {                       // نحاول نحول النص إلى أرقام
            p = new BigInteger(pField.getText().trim()); // نقرأ p من الحقل
            q = new BigInteger(qField.getText().trim()); // نقرأ q من الحقل
        } catch (NumberFormatException ex) {              // لو المدخل مو رقم
            errLabel.setText("Please enter whole numbers."); // رسالة خطأ
            setEnabled(false, false);                    // نقفل الأزرار
            return;                                      // نوقف
        }
        String err = RabinAlgorithm.validateKeys(p, q); // نفحص صلاحية p و q
        if (err != null) {                               // لو فيه خطأ
            errLabel.setText("⚠ " + err);                // نعرضه
            setEnabled(false, false);                    // نقفل الأزرار
            return;                                      // نوقف
        }
        n = p.multiply(q);                               // نحسب n = p × q
        nLabel.setText("PU = { n = " + n + " }      PR = { p = " + p + ", q = " + q + " }"); // نعرض المفاتيح
        showSteps(keySteps, RabinAlgorithm.keyGeneration(p, q)); // نعرض خطوات توليد المفاتيح
        setEnabled(true, false);                         // نفتح زر التشفير فقط
    }

    private void encrypt() { // يُستدعى عند الضغط على ENCRYPT
        clearFrom(2);               // نمسح نتائج التشفير وفك التشفير القديمة
        setEnabled(true, false);    // نقفل زر فك التشفير لين نشفر من جديد (إصلاح)
        if (n == null) return;      // لو ما تولدت مفاتيح نوقف
        try {                       // نحاول نقرأ الرسالة
            m = new BigInteger(mField.getText().trim()); // نقرأ M
        } catch (NumberFormatException ex) {              // لو مو رقم
            cLabel.setText("⚠ Enter a whole number for M."); // رسالة خطأ
            return;                                       // نوقف
        }
        if (m.signum() < 0 || m.compareTo(n) >= 0) {      // لو M سالبة أو أكبر من أو تساوي n
            cLabel.setText("⚠ M must satisfy 0 ≤ M < n  (n = " + n + ")"); // رسالة خطأ
            return;                                       // نوقف
        }
        c = RabinAlgorithm.encrypt(m, n);                 // نشفر: C = M² mod n
        showSteps(encSteps, RabinAlgorithm.encryptionSteps(m, n)); // نعرض خطوات التشفير
        cLabel.setText("Ciphertext  C = " + c);           // نعرض النص المشفر
        setEnabled(true, true);                           // نفتح زر فك التشفير
    }

    private void decrypt() { // يُستدعى عند الضغط على DECRYPT
        clearFrom(3);               // نمسح نتائج فك التشفير القديمة
        if (c == null) return;      // لو ما فيه نص مشفر نوقف
        RabinAlgorithm.Decryption d = RabinAlgorithm.decrypt(c, p, q); // نفك التشفير ونطلع الجذور الأربعة
        showSteps(decSteps, d.steps());                   // نعرض الخطوات
        boolean found = false;                            // هل لقينا الرسالة الأصلية بين الجذور؟
        for (BigInteger r : d.roots()) {                  // نمر على الجذور الأربعة
            boolean match = r.equals(m);                  // هل هذا الجذر يساوي M الأصلية؟
            found |= match;                               // نسجل لو لقيناها
            Label chip = new Label((match ? "✔ " : "") + r); // علامة صح قدام الجذر الصحيح
            chip.setStyle(MONO + "-fx-font-size: 16; -fx-font-weight: bold; -fx-padding: 6 12; -fx-background-radius: 20;" // شكل الكبسولة
                    + (match ? "-fx-background-color: #d9f0e4; -fx-text-fill: #1b6b45;"   // أخضر للصحيح
                             : "-fx-background-color: #e6e9f5; -fx-text-fill: #263b8c;")); // أزرق لباقي الجذور
            rootsPane.getChildren().add(chip);            // نضيف الكبسولة للواجهة
        }
        noteLabel.setText(found                           // نكتب الملاحظة حسب النتيجة
                ? "Only one root equals the original message M = " + m + ". In real systems, "
                  + "redundancy (e.g. a repeated block) is added to M so the receiver can tell which root is correct."
                : "⚠ Original M was not among the roots (check inputs).");
    }

    private void autoDemo() { // العرض التلقائي: مفاتيح + تشفير + فك تشفير بضغطة وحدة
        BigInteger[] pq = RabinAlgorithm.randomPrimes();  // نختار p و q عشوائيًا
        pField.setText(pq[0].toString());                 // نكتب p في الحقل
        qField.setText(pq[1].toString());                 // نكتب q في الحقل
        generateKeys();                                   // نولد المفاتيح
        if (n != null) {                                  // لو نجح التوليد
            mField.setText(RabinAlgorithm.randomMessage(n).toString()); // رسالة عشوائية
            encrypt();                                    // نشفر
            decrypt();                                    // نفك التشفير
        }
    }

    private void resetAll() { // زر Reset: يرجع كل شيء للوضع الافتراضي
        pField.setText("23");     // القيمة الافتراضية لـ p
        qField.setText("11");     // القيمة الافتراضية لـ q
        mField.setText("20");     // القيمة الافتراضية لـ M
        errLabel.setText("");     // نمسح الأخطاء
        clearFrom(1);             // نمسح كل النتائج والمفاتيح
        p = null;                 // نمسح p
        q = null;                 // نمسح q
        setEnabled(false, false); // نقفل الأزرار
    }

    // ------------------------------------------------------------ دوال مساعدة

    /** يمسح النتائج من القسم المحدد وما بعده (1=مفاتيح، 2=تشفير، 3=فك تشفير). */
    private void clearFrom(int section) {
        if (section <= 1) { keySteps.getChildren().clear(); nLabel.setText("n = ?"); n = null; }  // مسح قسم المفاتيح
        if (section <= 2) { encSteps.getChildren().clear(); cLabel.setText(""); c = null; m = null; } // مسح قسم التشفير
        decSteps.getChildren().clear();     // مسح خطوات فك التشفير
        rootsPane.getChildren().clear();    // مسح الجذور
        noteLabel.setText("");              // مسح الملاحظة
    }

    private void setEnabled(boolean encrypt, boolean decrypt) { // تفعيل أو تعطيل الأزرار
        encryptBtn.setDisable(!encrypt);    // disable عكس القيمة
        decryptBtn.setDisable(!decrypt);    // نفس الشيء
    }

    private void showSteps(VBox target, List<Step> steps) { // يعرض الخطوات كبطاقات داخل الحاوية
        target.getChildren().clear();       // نمسح القديم
        int i = 1;                          // عداد ترقيم الخطوات
        for (Step s : steps) {              // لكل خطوة
            Label t = new Label(i++ + ". " + s.title()); // العنوان مع الرقم
            t.setStyle("-fx-font-weight: bold; -fx-text-fill: #263b8c;"); // عريض وأزرق
            Label f = new Label(s.formula());            // الصيغة الرياضية
            f.setStyle(MONO + "-fx-text-fill: #777; -fx-font-size: 12;"); // رمادي وصغير
            Label r = new Label(s.result());             // النتيجة
            r.setWrapText(true);                         // لف النص لو طويل
            r.setStyle(MONO + "-fx-font-size: 14; -fx-text-fill: #222;"); // خط أحادي
            VBox card = new VBox(2, t, f, r);            // نرتبهم فوق بعض
            card.setStyle("-fx-background-color: #f6f7fc; -fx-background-radius: 10; -fx-padding: 8 10;"
                    + "-fx-border-color: #d5daf0; -fx-border-radius: 10;"); // شكل البطاقة الصغيرة
            target.getChildren().add(card);              // نضيفها للحاوية
        }
    }

    private static Label heading(String s) { // ينشئ عنوان كبير
        Label l = new Label(s);              // نص العنوان
        l.setStyle("-fx-font-size: 16; -fx-font-weight: bold;"); // حجم وعرض
        return l;                            // نرجعه
    }

    private static Label small(String s) {   // ينشئ نص وصفي صغير
        Label l = new Label(s);              // النص
        l.setWrapText(true);                 // لف النص
        l.setStyle("-fx-text-fill: #777; -fx-font-size: 12;"); // رمادي وصغير
        return l;                            // نرجعه
    }

    private static VBox labeled(String name, TextField f) { // حقل إدخال مع عنوان فوقه
        Label l = small(name);               // العنوان الصغير
        f.setMaxWidth(Double.MAX_VALUE);     // الحقل يتمدد
        VBox v = new VBox(3, l, f);          // العنوان فوق الحقل
        HBox.setHgrow(v, Priority.ALWAYS);   // يتمدد داخل الـ HBox
        return v;                            // نرجعه
    }

    public static void main(String[] args) { // نقطة البداية (يستدعيها Launcher)
        launch(args);                        // يشغل JavaFX ويستدعي start
    }
}
