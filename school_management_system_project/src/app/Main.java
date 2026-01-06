package app;


import java.util.ArrayList;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import controller.AuthController;
import model.User;
import model.UserDA;
import my_util.SecurityUtil;
import view.AuthView;

public class Main {

	public static void main(String[] args) {
      
        UserDA userDA = new UserDA();
        ArrayList<User> users = userDA.getAllUsers();
      
        // Try to launch the application and catch any exceptions
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new AuthView();
            }
        });
    }
}

