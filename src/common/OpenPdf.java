/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package common;

import dao.InventoryUtils;
import java.io.File;
import javax.swing.JOptionPane;

/**
 *
 * @author User
 */
public class OpenPdf {

    public static void openById(String id) { // الدالة تفتح ملف الفاتورة باستخدام معرّف الطلب (id)
        try {
            // التحقق مما إذا كان الملف موجودًا
            if (new File(InventoryUtils.billPath + id + ".pdf").exists()) {

                // إذا كان الملف موجودًا، يتم تشغيل أمر لفتحه (باستخدام rundll32)
                Process p = Runtime.getRuntime()
                .exec("rundll32 url.dll,FileProtocolHandler " + InventoryUtils.billPath + id + ".pdf");
            } else {
                // رسالة إذا لم يتم العثور على الملف
                JOptionPane.showMessageDialog(null, "File is not Exists");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e);
        }
    }
}
