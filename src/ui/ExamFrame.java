package ui;

import db.DBConnection;
import java.awt.Color;
import java.awt.Font;
import java.sql.*;
import java.util.*;
import javax.swing.*;
import javax.swing.Timer;

public class ExamFrame extends JFrame {

    int studentId;
    JLabel lblQuestion, lblTimer, lblQCount;
    JRadioButton optA, optB, optC, optD;
    JButton btnNext, btnSubmit;
    ButtonGroup bg;

    List<Question> questions = new ArrayList<>();
    int index = 0, score = 0, timeLeft = 600;
    Timer timer;

    public ExamFrame(String subject, int studentId) {

        this.studentId = studentId;

        /* COMMON UI */
        UIManager.put("Label.font", new Font("Segoe UI", Font.PLAIN, 14));
        UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 14));
        UIManager.put("OptionPane.font", new Font("Segoe UI", Font.PLAIN, 14));

        setTitle("Exam - " + subject);
        setSize(900, 600);
        setResizable(false);
        setLocationRelativeTo(null);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(245, 246, 250));

        /* HEADER */
        JPanel header = new JPanel(null);
        header.setBackground(new Color(33, 37, 41));
        header.setBounds(0, 0, 900, 50);

        JLabel lblExam = new JLabel("Online Examination - " + subject);
        lblExam.setForeground(Color.WHITE);
        lblExam.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblExam.setBounds(20, 15, 300, 20);
        header.add(lblExam);

        lblTimer = new JLabel("Time Left: 10:00");
        lblTimer.setForeground(Color.WHITE);
        lblTimer.setBounds(760, 15, 120, 20);
        header.add(lblTimer);

        add(header);

        /* QUESTION COUNT */
        lblQCount = new JLabel("Question 1 / 5");
        lblQCount.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblQCount.setBounds(30, 65, 200, 20);
        add(lblQCount);

        /* QUESTION */
        lblQuestion = new JLabel();
        lblQuestion.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblQuestion.setBounds(30, 95, 830, 40);
        add(lblQuestion);

        optA = new JRadioButton();
        optA.setBounds(50, 160, 800, 25);
        optB = new JRadioButton();
        optB.setBounds(50, 195, 800, 25);
        optC = new JRadioButton();
        optC.setBounds(50, 230, 800, 25);
        optD = new JRadioButton();
        optD.setBounds(50, 265, 800, 25);

        bg = new ButtonGroup();
        bg.add(optA); bg.add(optB); bg.add(optC); bg.add(optD);

        add(optA); add(optB); add(optC); add(optD);

        /* BUTTONS*/
        btnNext = new JButton("Next");
        btnNext.setBounds(300, 340, 120, 40);
        btnNext.setBackground(new Color(0, 123, 255));
        btnNext.setForeground(Color.WHITE);
        btnNext.setFocusPainted(false);

        btnSubmit = new JButton("Submit");
        btnSubmit.setBounds(450, 340, 120, 40);
        btnSubmit.setBackground(new Color(220, 53, 69));
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setFocusPainted(false);
        btnSubmit.setEnabled(false);

        add(btnNext);
        add(btnSubmit);

        /* LOGIC */
        loadQuestions(subject);
        showQuestion();
        startTimer();

        btnNext.addActionListener(e -> nextQuestion());
        btnSubmit.addActionListener(e -> submitExam());

        setVisible(true);
    }

    /* LOAD QUESTIONS */
    void loadQuestions(String subject) {
        try {
            Connection con = DBConnection.getConnection();
            String sql = "SELECT * FROM questions WHERE subject=? ORDER BY RAND() LIMIT 5";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, subject);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                questions.add(new Question(
                        rs.getString("question"),
                        rs.getString("option_a"),
                        rs.getString("option_b"),
                        rs.getString("option_c"),
                        rs.getString("option_d"),
                        rs.getString("correct_option")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void showQuestion() {
        bg.clearSelection();
        Question q = questions.get(index);

        lblQCount.setText("Question " + (index + 1) + " / " + questions.size());
        lblQuestion.setText((index + 1) + ". " + q.question);

        optA.setText("A. " + q.a);
        optB.setText("B. " + q.b);
        optC.setText("C. " + q.c);
        optD.setText("D. " + q.d);
    }

    void nextQuestion() {
        checkAnswer();
        index++;

        if (index < questions.size()) {
            showQuestion();

            if (index == questions.size() - 1) {
                btnNext.setEnabled(false);
                btnSubmit.setEnabled(true);
            }
        }
    }

    void checkAnswer() {
        String ans =
                optA.isSelected() ? "A" :
                optB.isSelected() ? "B" :
                optC.isSelected() ? "C" :
                optD.isSelected() ? "D" : null;

        if (ans != null && ans.equals(questions.get(index).correct)) {
            score++;
        }
    }

    void startTimer() {
        timer = new Timer(1000, e -> {
            timeLeft--;
            int min = timeLeft / 60;
            int sec = timeLeft % 60;
            lblTimer.setText(String.format("Time Left: %02d:%02d", min, sec));

            if (timeLeft <= 0) submitExam();
        });
        timer.start();
    }

    void submitExam() {

        checkAnswer();
        timer.stop();

        int total = questions.size();
        boolean pass = score >= 3;
        String status = pass ? "PASS" : "FAIL";

        try {
            Connection con = DBConnection.getConnection();
            String sql = "INSERT INTO result(student_id, subject, score, exam_date) VALUES (?,?,?,NOW())";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, studentId);
            ps.setString(2, getTitle().replace("Exam - ", ""));
            ps.setInt(3, score);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }

        JOptionPane.showMessageDialog(this,
                "Exam Finished\n\n"
              + "Score : " + score + " / " + total + "\n"
              + "Result: " + status,
                "Result",
                pass ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE
        );

        dispose();
    }
}
