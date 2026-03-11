/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package helpers;

// 1. ✅ الاستيرادات الصحيحة لكائنات JDBC
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException; // لاستخدامها في إغلاق الموارد بشكل صحيح

import dao.ConnectionProvider;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author User
 */
public class UIHelper {
   // ================== دوال قاعدة البيانات ==================
    
    /**
     * INSERT/UPDATE/DELETE
     */
    public static int executeSQL(String sql, Object... params) {
        // 🛑 تم تغيير النوع إلى java.sql.Connection
        Connection con = null; 
        PreparedStatement ps = null;
        try {
            con = ConnectionProvider.getcon();
            ps = con.prepareStatement(sql);
            
            // تعيين جميع المعاملات
            for (int i = 0; i < params.length; i++) {
                // ps.setObject(index, value)
                ps.setObject(i + 1, params[i]);
            }
            
            return ps.executeUpdate();
            
        } catch (Exception e) {
            showError("خطأ في قاعدة البيانات: " + e.getMessage());
            return -1;
        } finally {
            // 🛑 تم تعديل closeResources لاستقبال الأنواع الصحيحة
            closeResources(null, ps, con);
        }
    }
    
    /**
     *
     */
    public static ResultSet getResultSet(String sql, Object... params) {
        // 🛑 تم تغيير النوع إلى java.sql.Connection
        Connection con = null; 
        PreparedStatement ps = null;
        try {
            con = ConnectionProvider.getcon();
            ps = con.prepareStatement(sql);
            
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            
            return ps.executeQuery();
            
        } catch (Exception e) {
            showError("خطأ في جلب البيانات: " + e.getMessage());
            // 🛑 من المهم إغلاق الموارد حتى لو حدث خطأ هنا
            closeResources(null, ps, con);
            return null;
        }
    }
    
    /**
     */
    public static boolean checkDuplicate(String table, String column, String value, int excludeId) {
        ResultSet rs = null;
        // يجب أن نعلن عن الاتصال هنا أيضاً لإغلاقه في النهاية
        Connection con = null;
        PreparedStatement ps = null;

        try {
            String sql = "SELECT COUNT(*) FROM " + table + " WHERE " + column + " = ?";
            if (excludeId > 0) {
                // يجب أن تكون id_column هي اسم عمود المفتاح الأساسي الفعلي (مثل appuser_pk)
                sql += " AND id_column != ?"; 
                
                // 🛑 استخدام executeSQL لجلب ResultSet يتطلب التعامل مع إغلاق الموارد داخل executeSQL
                // الأفضل هنا هو إعادة بناء الدالة لتكون مستقلة وتغلق مواردها.

                con = ConnectionProvider.getcon();
                ps = con.prepareStatement(sql);
                ps.setString(1, value);
                ps.setInt(2, excludeId);
            } else {
                
                con = ConnectionProvider.getcon();
                ps = con.prepareStatement(sql);
                ps.setString(1, value);
            }
            
            rs = ps.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
            
        } catch (Exception e) {
            showError("خطأ في التحقق من التكرار: " + e.getMessage());
            return false;
        } finally {
            // 🛑 إغلاق الموارد الخاصة بهذه الدالة
            closeResources(rs, ps, con);
        }
    }
    
    // ================== دوال الواجهة ==================
    
    // ... باقي دوال الواجهة (addUser, updateUser, addProduct, إلخ) لم تتغير محتواها
    // وهي تستخدم executeSQL بشكل صحيح الآن.

    public static boolean addUser(String name, String mobile, String email, String password, String address, String status) {
        String sql = "INSERT INTO appuser (userRole, name, mobileNumber, email, password, address, status) " +
                      "VALUES ('Admin', ?, ?, ?, ?, ?, ?)";
        
        int result = executeSQL(sql, name, mobile, email, password, address, status);
        return result > 0;
    }
    
    /**
     * ManageUser
     */
    public static boolean updateUser(int userId, String name, String mobile, String email, 
                                     String password, String address, String status, boolean changePassword) {
        
        if (changePassword && !password.isEmpty()) {
            // تحديث مع الباسوورد
            String sql = "UPDATE appuser SET name=?, mobileNumber=?, email=?, password=?, address=?, status=? " +
                          "WHERE appuser_pk=?";
            return executeSQL(sql, name, mobile, email, password, address, status, userId) > 0;
        } else {
            // تحديث بدون الباسوورد
            String sql = "UPDATE appuser SET name=?, mobileNumber=?, email=?, address=?, status=? " +
                          "WHERE appuser_pk=?";
            return executeSQL(sql, name, mobile, email, address, status, userId) > 0;
        }
    }
    
    /**
     * ManageProduct
     */
    public static boolean addProduct(String name, int quantity, double price, String description, int categoryId) {
        String sql = "INSERT INTO product (name, quantity, price, description, category_fk) VALUES (?, ?, ?, ?, ?)";
        return executeSQL(sql, name, quantity, price, description, categoryId) > 0;
    }
    
    /**
     * ManageProduct
     */
    public static boolean updateProduct(int productId, String name, int quantity, double price, String description, int categoryId) {
        String sql = "UPDATE product SET name=?, quantity=?, price=?, description=?, category_fk=? WHERE product_pk=?";
        return executeSQL(sql, name, quantity, price, description, categoryId, productId) > 0;
    }
    
    /**
     * ManageCustomer
     */
    public static boolean addCustomer(String name, String mobile, String email) {
        String sql = "INSERT INTO customer (name, mobileNumber, email) VALUES (?, ?, ?)";
        return executeSQL(sql, name, mobile, email) > 0;
    }
    
    /**
     * ManageCustomer
     */
    public static boolean updateCustomer(int customerId, String name, String mobile, String email) {
        String sql = "UPDATE customer SET name=?, mobileNumber=?, email=? WHERE customer_pk=?";
        return executeSQL(sql, name, mobile, email, customerId) > 0;
    }
    
    /**
     * ManageCategory
     */
    public static boolean addCategory(String name) {
        String sql = "INSERT INTO category (name) VALUES (?)";
        return executeSQL(sql, name) > 0;
    }
    
    /**
     * ManageCategory
     */
    public static boolean updateCategory(int categoryId, String name) {
        String sql = "UPDATE category SET name=? WHERE category_pk=?";
        return executeSQL(sql, name, categoryId) > 0;
    }
    
    // ================== دوال عامة ==================
    
    /**
     * 
     */
    public static void clearTable(JTable table) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
    }
    
    /**
     * ResultSet
     */
    public static void fillTable(JTable table, ResultSet rs, String[] columns) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        clearTable(table);
        
        try {
            while (rs != null && rs.next()) {
                Object[] row = new Object[columns.length];
                for (int i = 0; i < columns.length; i++) {
                    // القراءة باستخدام اسم العمود (الأكثر أماناً) أو الفهرس (كما فعلت)
                    row[i] = rs.getObject(i + 1); 
                }
                model.addRow(row);
            }
        } catch (Exception e) {
            showError("خطأ في ملء الجدول: " + e.getMessage());
        } finally {
            // ملاحظة: من الأفضل إغلاق rs في الكود الذي استدعى fillTable
            // لكن لتبسيط الكود، يمكن إغلاقه هنا إذا لم يتم استخدامه مرة أخرى.
            try { if (rs != null) rs.close(); } catch (SQLException e) {}
        }
    }
    
    /**
     */
    public static void clearFields(JTextField... fields) {
        for (JTextField field : fields) {
            field.setText("");
        }
    }
    
    /**
     */
    public static boolean isFieldEmpty(JTextField field) {
        return field.getText().trim().isEmpty();
    }
    
    /**
     * تحقق من عدة حقول
     */
    public static boolean validateFields(JTextField... fields) {
        for (JTextField field : fields) {
            if (isFieldEmpty(field)) {
                // عرض رسالة خطأ للحقل الفارغ المحدد
                showError("الرجاء ملء الحقل: " + field.getName()); 
                return false;
            }
        }
        return true;
    }
    
    /**
     */
    public static void setButtonsState(boolean saveEnabled, boolean updateEnabled, JButton saveBtn, JButton updateBtn) {
        saveBtn.setEnabled(saveEnabled);
        updateBtn.setEnabled(updateEnabled);
    }
    
    /**
     */
    public static void showSuccess(String message) {
        JOptionPane.showMessageDialog(null, message, "نجاح", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     */
    public static void showError(String message) {
        JOptionPane.showMessageDialog(null, message, "خطأ", JOptionPane.ERROR_MESSAGE);
    }
    
    /**
     */
    public static boolean confirm(String message) {
        int result = JOptionPane.showConfirmDialog(null, message, "تأكيد", JOptionPane.YES_NO_OPTION);
        return result == JOptionPane.YES_OPTION;
    }
    
    /**
     */
    public static void closeResources(ResultSet rs, PreparedStatement ps, Connection con) {
        try { if (rs != null) rs.close(); } catch (SQLException e) {}
        try { if (ps != null) ps.close(); } catch (SQLException e) {}
        try { if (con != null) con.close(); } catch (SQLException e) {}
    }
}
