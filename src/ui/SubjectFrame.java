package ui;

import java.awt.Color;
import java.awt.Font;
import javax.swing.*;
import java.awt.event.*;

public class SubjectFrame extends JFrame {

    int studentId;
    JRadioButton rbC, rbCpp, rbJava, rbPython;
    JButton btnStart;
    ButtonGroup bg;

    public SubjectFrame(int studentId) {

        this.studentId = studentId;

        UIManager.put("Label.font", new Font("Segoe UI", Font.PLAIN, 14));
        UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 14));
        UIManager.put("OptionPane.font", new Font("Segoe UI", Font.PLAIN, 14));

        setTitle("Select Subject");
        setSize(360, 320);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(Color.WHITE);

        JLabel lblTitle = new JLabel("Choose Subject");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setBounds(110, 20, 200, 30);
        add(lblTitle);

        rbC = new JRadioButton("C");
        rbC.setBounds(120, 90, 120, 25);

        rbCpp = new JRadioButton("C++");
        rbCpp.setBounds(120, 120, 120, 25);

        rbJava = new JRadioButton("Java");
        rbJava.setBounds(120, 150, 120, 25);

        rbPython = new JRadioButton("Python");
        rbPython.setBounds(120, 180, 120, 25);

        bg = new ButtonGroup();
        bg.add(rbC);
        bg.add(rbCpp);
        bg.add(rbJava);
        bg.add(rbPython);

        add(rbC);
        add(rbCpp);
        add(rbJava);
        add(rbPython);

        btnStart = new JButton("Start Exam");
        btnStart.setBounds(110, 225, 140, 35);
        btnStart.setBackground(new Color(40, 167, 69));
        btnStart.setForeground(Color.WHITE);
        btnStart.setFocusPainted(false);
        add(btnStart);

        btnStart.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                startExam();
            }
        });
        
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void startExam() {

        String subject = null;

        if (rbC.isSelected()) subject = "C";
        else if (rbCpp.isSelected()) subject = "CPP";
        else if (rbJava.isSelected()) subject = "JAVA";
        else if (rbPython.isSelected()) subject = "PYTHON";

        if (subject == null) {
            JOptionPane.showMessageDialog(this, "Please select a subject");
            return;
        }

        new ExamFrame(subject, studentId);
        dispose();
    }
}
