/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

import dao.AdminDAO;
import dao.IAdminDAO;
import model.Admin;

/**
 *
 * @author ASUS
 */
public class AdminService implements IAdminService{
    private IAdminDAO adminDAO = new AdminDAO();
    
    @Override
    public Admin login(String username, String password) {
        return adminDAO.login(username, password);
    }
    
}
