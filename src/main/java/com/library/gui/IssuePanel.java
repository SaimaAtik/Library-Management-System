package com.library.gui;

import com.library.dao.IssueDAO;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class IssuePanel extends JPanel {
    private final JTextField studentId=Theme.field(18), bookId=Theme.field(18), dueDate=Theme.field(18);
    private final IssueDAO dao=new IssueDAO();

    public IssuePanel(){
        setOpaque(false);setLayout(new BorderLayout(0,18));add(Theme.heading("Issue Books"),BorderLayout.NORTH);
        JPanel card=Theme.card();card.setLayout(new GridBagLayout());GridBagConstraints g=new GridBagConstraints();
        g.insets=new Insets(10,10,10,10);g.fill=GridBagConstraints.HORIZONTAL;g.weightx=1;
        addField(card,g,0,"Student ID",studentId);addField(card,g,1,"Book ID",bookId);addField(card,g,2,"Due date (YYYY-MM-DD)",dueDate);
        dueDate.setText(LocalDate.now().plusDays(14).toString());
        JButton issue=Theme.button("Issue Book",Theme.BLUE);issue.addActionListener(e->issue());
        g.gridx=0;g.gridy=3;g.gridwidth=2;card.add(issue,g);
        JLabel note=new JLabel("<html><b>Note:</b> The system checks the student and book records and updates the available copy count automatically.</html>");
        note.setForeground(Theme.MUTED);g.gridy=4;card.add(note,g);
        add(card,BorderLayout.NORTH);
    }
    private void addField(JPanel p,GridBagConstraints g,int y,String label,JTextField f){
        JPanel w=new JPanel(new BorderLayout(0,6));w.setOpaque(false);w.add(Theme.label(label),BorderLayout.NORTH);w.add(f);
        g.gridx=0;g.gridy=y;g.gridwidth=2;p.add(w,g);
    }
    private void issue(){
        try{
            if(studentId.getText().trim().isEmpty()||bookId.getText().trim().isEmpty())throw new IllegalArgumentException("Enter both Student ID and Book ID.");
            LocalDate due=LocalDate.parse(dueDate.getText().trim());
            if(!due.isAfter(LocalDate.now()))throw new IllegalArgumentException("Due date must be in the future.");
            dao.issue(studentId.getText().trim(),bookId.getText().trim(),due);
            JOptionPane.showMessageDialog(this,"Book issued successfully. Due date: "+due);
            studentId.setText("");bookId.setText("");
        }catch(DateTimeParseException e){error("Enter due date in YYYY-MM-DD format.");}
        catch(Exception e){error(e.getMessage());}
    }
    private void error(String msg){JOptionPane.showMessageDialog(this,msg,"Issue book",JOptionPane.ERROR_MESSAGE);}
}
