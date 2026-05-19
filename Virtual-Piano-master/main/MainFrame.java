package main;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

import main.util.CustomGridBagConstraints;

public class MainFrame extends JFrame {
    
    private Piano piano;
    private Recorder recorder;
    private JButton btnRecord;
    private JButton btnStop;
    private JButton btnPlay;
    private JList<String> melodyList;
    
    private JPanel createContentPanel() {
        piano = new Piano();
        recorder = new Recorder();
        piano.setRecorder(recorder);
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new GridBagLayout());
        contentPanel.add(piano, new CustomGridBagConstraints(0, 1));
        
        return contentPanel;
    }
    
    private void requestPianoFocus() {
        piano.requestFocusInWindow();
    }
    
    private JPanel createControlPanel() {
        JPanel panel = new JPanel();
        
        btnRecord = new JButton("Запись");
        btnStop = new JButton("Стоп");
        btnPlay = new JButton("Воспроизвести");
        
        btnRecord.setFocusable(false);
        btnStop.setFocusable(false);
        btnPlay.setFocusable(false);
        
        btnRecord.addActionListener(e -> {
            recorder.startRecording();
            btnRecord.setEnabled(false);
            btnStop.setEnabled(true);
            btnPlay.setEnabled(false);
            requestPianoFocus();
        });
        
        btnStop.addActionListener(e -> {
            recorder.stopRecording();
            btnRecord.setEnabled(true);
            btnStop.setEnabled(false);
            btnPlay.setEnabled(true);
            updateMelodyList();
            requestPianoFocus();
        });
        
        btnPlay.addActionListener(e -> {
            int selected = melodyList.getSelectedIndex();
            if (selected >= 0) {
                recorder.playMelody(selected, piano);
            } else if (recorder.getMelodiesCount() > 0) {
                recorder.playMelody(recorder.getMelodiesCount() - 1, piano);
            }
            requestPianoFocus();
        });
        
        panel.add(btnRecord);
        panel.add(btnStop);
        panel.add(btnPlay);
        
        melodyList = new JList<>();
        melodyList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(melodyList);
        scroll.setPreferredSize(new Dimension(150, 80));
        panel.add(scroll);
        
        btnStop.setEnabled(false);
        btnPlay.setEnabled(false);
        
        return panel;
    }
    
    private void updateMelodyList() {
        String[] melodies = recorder.getMelodyList().toArray(new String[0]);
        melodyList.setListData(melodies);
    }
    
    public MainFrame() {
        super("Virtual Piano");
        setLayout(new BorderLayout());
        add(createContentPanel(), BorderLayout.CENTER);
        add(createControlPanel(), BorderLayout.SOUTH);
        
        // Автоматически подгоняем размер под содержимое
        pack();
        

        setMinimumSize(new Dimension(750, 450));
        
        setLocationByPlatform(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);
        setVisible(true);
        
        piano.requestFocusInWindow();
    }
}