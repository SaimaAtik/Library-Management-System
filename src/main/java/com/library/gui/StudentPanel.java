package com.library.gui;

import com.library.dao.StudentDAO;
import com.library.model.Student;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class StudentPanel extends JPanel {
    private final StudentDAO dao = new StudentDAO();
    private final JTextField id=Theme.field(10), name=Theme.field(16), dept=Theme.field(14), phone=Theme.field(12), email=Theme.field(16), search=Theme.field(18);
    private final DefaultTableModel model=new DefaultTableModel(new String[]{"Student ID","Name","Department","Phone","Email"},0){
        public boolean isCellEditable(int r,int c){return false;}
    };
    private final JTable table=new JTable(model);

    public StudentPanel(){
        setLayout(new BorderLayout(0,15));setOpaque(false);add(Theme.heading("Manage Students"),BorderLayout.NORTH);
        JPanel form=Theme.card();form.setLayout(new GridBagLayout());GridBagConstraints g=new GridBagConstraints();
        g.insets=new Insets(6,7,6,7);g.fill=GridBagConstraints.HORIZONTAL;
        addField(form,g,0,0,"Student ID",id);addField(form,g,1,0,"Full name",name);addField(form,g,2,0,"Department",dept);
        addField(form,g,0,1,"Phone",phone);addField(form,g,1,1,"Email",email);
        JPanel buttons=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));buttons.setOpaque(false);
        JButton add=Theme.button("Add Student",Theme.BLUE),update=Theme.button("Update Selected",new Color(28,151,116)),
            del=Theme.button("Delete Selected",new Color(190,65,65)),clear=Theme.button("Clear",new Color(105,116,132));
        add.addActionListener(e->save(false));update.addActionListener(e->save(true));del.addActionListener(e->delete());clear.addActionListener(e->clear());
        buttons.add(add);buttons.add(update);buttons.add(del);buttons.add(clear);
        g.gridx=0;g.gridy=2;g.gridwidth=3;form.add(buttons,g);
        JPanel searchBar=new JPanel(new FlowLayout(FlowLayout.RIGHT));searchBar.setOpaque(false);searchBar.add(new JLabel("Search:"));searchBar.add(search);
        JButton find=Theme.button("Search",Theme.NAVY);find.addActionListener(e->load());searchBar.add(find);
        JPanel north=new JPanel(new BorderLayout(0,8));north.setOpaque(false);north.add(form);north.add(searchBar,BorderLayout.SOUTH);
        JPanel body=new JPanel(new BorderLayout(0,12));body.setOpaque(false);body.add(north,BorderLayout.NORTH);
        table.setRowHeight(30);table.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,13));body.add(new JScrollPane(table));
        add(body,BorderLayout.CENTER);
        table.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&table.getSelectedRow()>=0)fill();});
        load();
    }
    private void addField(JPanel p,GridBagConstraints g,int x,int y,String label,JTextField f){
        JPanel w=new JPanel(new BorderLayout(0,5));w.setOpaque(false);w.add(Theme.label(label),BorderLayout.NORTH);w.add(f);
        g.gridx=x;g.gridy=y;g.gridwidth=1;p.add(w,g);
    }
    private void load(){try{model.setRowCount(0);for(Student s:dao.getAll(search.getText()))model.addRow(new Object[]{s.getId(),s.getName(),s.getDepartment(),s.getPhone(),s.getEmail()});}catch(Exception e){error(e);}}
    private void save(boolean update){
        try{
            if(id.getText().trim().isEmpty()||name.getText().trim().isEmpty()||dept.getText().trim().isEmpty())throw new IllegalArgumentException("Student ID, name and department are required.");
            if(update&&table.getSelectedRow()<0)throw new IllegalArgumentException("Select a student first.");
            dao.save(new Student(id.getText().trim(),name.getText().trim(),dept.getText().trim(),phone.getText().trim(),email.getText().trim()),update);
            JOptionPane.showMessageDialog(this,update?"Student updated.":"Student registered.");clear();load();
        }catch(Exception e){error(e);}
    }
    private void delete(){
        int r=table.getSelectedRow();if(r<0){error(new Exception("Select a student first."));return;}
        String sid=model.getValueAt(table.convertRowIndexToModel(r),0).toString();
        if(JOptionPane.showConfirmDialog(this,"Delete student "+sid+"?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)
            try{dao.delete(sid);load();clear();}catch(Exception e){error(e);}
    }
    private void fill(){int r=table.convertRowIndexToModel(table.getSelectedRow());id.setText(""+model.getValueAt(r,0));name.setText(""+model.getValueAt(r,1));dept.setText(""+model.getValueAt(r,2));phone.setText(""+model.getValueAt(r,3));email.setText(""+model.getValueAt(r,4));}
    private void clear(){id.setText("");name.setText("");dept.setText("");phone.setText("");email.setText("");table.clearSelection();}
    private void error(Exception e){JOptionPane.showMessageDialog(this,e.getMessage(),"Library system",JOptionPane.ERROR_MESSAGE);}
}
