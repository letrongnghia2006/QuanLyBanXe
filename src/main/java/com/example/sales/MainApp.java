package com.example.sales;

import com.example.sales.controller.*;
import com.example.sales.dao.impl.*;
import com.example.sales.service.impl.*;
import com.example.sales.view.*;

import javax.swing.*;

public class MainApp {
    public static void main(String[] args) {
        // Thiết lập LookAndFeel cho giao diện giống hệ điều hành
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        // 1. Khởi tạo tầng DAO
        CategoryDAOImpl categoryDAO = new CategoryDAOImpl();
        CustomerDAOImpl customerDAO = new CustomerDAOImpl();
        EmployeeDAOImpl employeeDAO = new EmployeeDAOImpl();
        PurchaseOrderDAOImpl purchaseOrderDAO = new PurchaseOrderDAOImpl();
        PurchaseOrderDetailDAOImpl poDetailDAO = new PurchaseOrderDetailDAOImpl();
        SalesOrderDAOImpl salesOrderDAO = new SalesOrderDAOImpl();
        SalesOrderDetailDAOImpl soDetailDAO = new SalesOrderDetailDAOImpl();
        SupplierDAOImpl supplierDAO = new SupplierDAOImpl();
        WarrantyDAOImpl warrantyDAO = new WarrantyDAOImpl();
        ProductDAOImpl productDAO = new ProductDAOImpl();
        StatisticDAOImpl statisticDAO = new StatisticDAOImpl();

        // 2. Khởi tạo tầng Service
        CategoryServiceImpl categoryService = new CategoryServiceImpl(categoryDAO);
        CustomerServiceImpl customerService = new CustomerServiceImpl(customerDAO);
        EmployeeServiceImpl employeeService = new EmployeeServiceImpl(employeeDAO);
        PurchaseOrderServiceImpl purchaseOrderService = new PurchaseOrderServiceImpl(purchaseOrderDAO, supplierDAO, employeeDAO);
        PurchaseOrderDetailServiceImpl poDetailService = new PurchaseOrderDetailServiceImpl(poDetailDAO, purchaseOrderDAO, productDAO);
        SalesOrderServiceImpl salesOrderService = new SalesOrderServiceImpl(salesOrderDAO, customerDAO, employeeDAO);
        SalesOrderDetailServiceImpl soDetailService = new SalesOrderDetailServiceImpl(soDetailDAO, salesOrderDAO, productDAO);
        SupplierServiceImpl supplierService = new SupplierServiceImpl(supplierDAO);
        WarrantyServiceImpl warrantyService = new WarrantyServiceImpl(warrantyDAO, productDAO, salesOrderDAO);
        ProductServiceImpl productService = new ProductServiceImpl(productDAO, categoryDAO);
        StatisticServiceImpl statisticService = new StatisticServiceImpl(statisticDAO);

        // 3. Khởi tạo tầng Controller
        CategoryController categoryController = new CategoryController(categoryService);
        CustomerController customerController = new CustomerController(customerService);
        EmployeeController employeeController = new EmployeeController(employeeService);
        PurchaseOrderController purchaseOrderController = new PurchaseOrderController(purchaseOrderService);
        PurchaseOrderDetailController poDetailController = new PurchaseOrderDetailController(poDetailService);
        SalesOrderController salesOrderController = new SalesOrderController(salesOrderService);
        SalesOrderDetailController soDetailController = new SalesOrderDetailController(soDetailService);
        SupplierController supplierController = new SupplierController(supplierService);
        WarrantyController warrantyController = new WarrantyController(warrantyService);
        ProductController productController = new ProductController(productService);
        StatisticController statisticController = new StatisticController(statisticService);

        // Khởi chạy GUI
        SwingUtilities.invokeLater(() -> {

            // --- BƯỚC MỚI: HIỂN THỊ ĐĂNG NHẬP ---
            LoginDialog loginDlg = new LoginDialog(null); // Truyền null vì chưa có MainFrame
            loginDlg.setVisible(true);

            // Kiểm tra kết quả đăng nhập
            if (loginDlg.isSucceeded()) {

                // 4. Khởi tạo tầng View / Panel (Chỉ khởi tạo sau khi đăng nhập thành công)
                CategoryManagementPanel categoryPanel = new CategoryManagementPanel(categoryController);
                CustomerManagementPanel customerPanel = new CustomerManagementPanel(customerController);
                EmployeeManagementPanel employeePanel = new EmployeeManagementPanel(employeeController);
                PurchaseOrderManagementPanel poPanel = new PurchaseOrderManagementPanel(purchaseOrderController, supplierController,employeeController );
                PurchaseOrderDetailManagementPanel poDetailPanel = new PurchaseOrderDetailManagementPanel(poDetailController, purchaseOrderController, productController);
                SalesOrderManagementPanel soPanel = new SalesOrderManagementPanel(salesOrderController, customerController, employeeController);
                SalesOrderDetailManagementPanel soDetailPanel = new SalesOrderDetailManagementPanel( soDetailController ,salesOrderController, productController );
                SupplierManagementPanel supplierPanel = new SupplierManagementPanel(supplierController);
                WarrantyPanel warrantyPanel = new WarrantyPanel(warrantyController);
                VehiclesPanel vehiclesPanel = new VehiclesPanel(productController, categoryController);
                StatisticPanel statisticPanel = new StatisticPanel(statisticController);

                // 5. Nạp tất cả vào MainFrame
                MainFrame frame = new MainFrame(
                        categoryPanel,
                        customerPanel,
                        employeePanel,
                        poPanel,
                        poDetailPanel,
                        soPanel,
                        soDetailPanel,
                        supplierPanel,
                        warrantyPanel,
                        vehiclesPanel,
                        statisticPanel
                );

                // Cập nhật tên Admin trên header (nếu MainFrame có hàm hỗ trợ)
                // frame.setLoggedUser(loginDlg.getUsername());

                frame.setVisible(true);
            } else {
                // Nếu người dùng bấm "Thoát" hoặc đóng cửa sổ đăng nhập
                System.exit(0);
            }
        });
    }
}