package rabin; // نفس الحزمة حقت باقي الملفات

/**
 * كلاس التشغيل: هذا هو اللي تشغّله من IntelliJ.
 * السبب: لو شغلنا RabinApp مباشرة (وهو يرث من Application) تطلع رسالة
 * "JavaFX runtime components are missing". هذا الكلاس العادي يتجاوز المشكلة.
 */
public class Launcher { // كلاس عادي ما يرث من Application
    public static void main(String[] args) { // نقطة بداية البرنامج
        RabinApp.main(args); // نستدعي main حق التطبيق الأساسي، ومنها يشتغل JavaFX
    }
}
