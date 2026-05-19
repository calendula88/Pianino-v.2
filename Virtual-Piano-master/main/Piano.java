package main;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JPanel;

import music.MusicManager;
import music.MusicalNote;
import resource.LayoutConstant;

public class Piano extends JPanel {

    // 2 октавы на экране (24 клавиши)
    private static final int NUM_OCTAVES = 2;
    private static final int NUM_KEYS = 24;
    private static final int NUM_KEYS_PER_OCTAVE = 12;
    private static final int KEY_NOT_FOUND = -1;

    // Диапазон: C4 (48), C5 (60), C6 (72)
    private static final int MIN_BASE_PITCH = 48;
    private static final int MAX_BASE_PITCH = 72;
    private int basePitch = MIN_BASE_PITCH;

    private List<PianoKey> pianoKeys;
    private Pedal pedal;
    
    private int width;
    private int height;
    private Point pedalPos;
    
    private int currentHovered = KEY_NOT_FOUND;
    
    private Map<Integer, Integer> keyMap;
    
    private Recorder recorder;
    private int activeNotesCount = 0;
    
    public Piano() {
        createKeys();        
        createPedal();
        initKeyMap();
        
        height = LayoutConstant.keyFrameHeight + LayoutConstant.pedalPadding +
                 LayoutConstant.pedalHeight;
        setPreferredSize(new Dimension(width, height));
        setFocusable(true);
        
        addMouseMotionListener(new PianoMouseMotionListener());
        addMouseListener(new PianoMouseListener());
        addKeyListener(new PianoViewKeyListener());
    }

    private void initKeyMap() {
        keyMap = new HashMap<Integer, Integer>();
        
        // Первая октава (клавиши Z-M)
        keyMap.put(KeyEvent.VK_Z, 0);
        keyMap.put(KeyEvent.VK_S, 1);
        keyMap.put(KeyEvent.VK_X, 2);
        keyMap.put(KeyEvent.VK_D, 3);
        keyMap.put(KeyEvent.VK_C, 4);
        keyMap.put(KeyEvent.VK_V, 5);
        keyMap.put(KeyEvent.VK_G, 6);
        keyMap.put(KeyEvent.VK_B, 7);
        keyMap.put(KeyEvent.VK_H, 8);
        keyMap.put(KeyEvent.VK_N, 9);
        keyMap.put(KeyEvent.VK_J, 10);
        keyMap.put(KeyEvent.VK_M, 11);
        
        // Вторая октава (клавиши Q-U)
        keyMap.put(KeyEvent.VK_Q, 12);
        keyMap.put(KeyEvent.VK_2, 13);
        keyMap.put(KeyEvent.VK_W, 14);
        keyMap.put(KeyEvent.VK_3, 15);
        keyMap.put(KeyEvent.VK_E, 16);
        keyMap.put(KeyEvent.VK_R, 17);
        keyMap.put(KeyEvent.VK_5, 18);
        keyMap.put(KeyEvent.VK_T, 19);
        keyMap.put(KeyEvent.VK_6, 20);
        keyMap.put(KeyEvent.VK_Y, 21);
        keyMap.put(KeyEvent.VK_7, 22);
        keyMap.put(KeyEvent.VK_U, 23);
    }
    
    private void createKeys() {
        pianoKeys = new ArrayList<PianoKey>();
        
        int pianoKeyCurLeft = LayoutConstant.pianoKeyLeft;
        
        for (int i = 0; i < NUM_KEYS; i++) {
            PianoKey pianoKey = new PianoKey(this, i);
            
            if (pianoKey.isChromatic()) {
                pianoKey.setBounds(new Rectangle(
                        pianoKeyCurLeft - LayoutConstant.chromaticKeyWidth / 2,
                        LayoutConstant.pianoKeyTop,
                        LayoutConstant.chromaticKeyWidth,
                        LayoutConstant.chromaticKeyHeight));
            } else {
                pianoKey.setBounds(new Rectangle(
                        pianoKeyCurLeft,
                        LayoutConstant.pianoKeyTop,
                        LayoutConstant.plainKeyWidth,
                        LayoutConstant.plainKeyHeight));
                pianoKeyCurLeft += LayoutConstant.keyLeftOffset;
            }
            
            pianoKey.addListener(new PianoPianoKeyListener());
            
            pianoKeys.add(pianoKey);
        }
        
        width = pianoKeyCurLeft;
    }

    private void createPedal() {
        pedal = new Pedal();
        pedal.addListener(new PianoPedalListener());
        pedalPos = new Point((width - LayoutConstant.pedalWidth) / 2,
                              LayoutConstant.keyFrameHeight + LayoutConstant.pedalPadding);
    }
    
    public void reset() {
        pedal.setDown(false);
        for (PianoKey pianoKey: pianoKeys) {
            pianoKey.setDown(false);
        }
        activeNotesCount = 0;
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        paintKeys(g);
        paintPedalArea(g);
    }

    private void paintKeys(Graphics g) {        
        for (int i = 0; i < NUM_KEYS; i++) {
            g.setColor(PianoKey.COLOR_KEY_FRAME);
            g.drawRect(LayoutConstant.keyFrameLeft + i * LayoutConstant.keyLeftOffset,
                       LayoutConstant.keyFrameTop, LayoutConstant.keyFrameWidth - 1,
                       LayoutConstant.keyFrameHeight - 1);
        }
        
        for (PianoKey key: pianoKeys) {
            if (!key.isChromatic()) {
                g.setColor(key.getFillColor());
                Rectangle bounds = key.getBounds();
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
        }
        
        for (PianoKey key: pianoKeys) {
            if (key.isChromatic()) {
                g.setColor(key.getFillColor());
                Rectangle bounds = key.getBounds();
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
        }
        
        g.setFont(LayoutConstant.instrumentNumberFont);
        g.setColor(java.awt.Color.BLACK);
        
        String[] noteNames = {"C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B"};
        
        for (PianoKey key : pianoKeys) {
            Rectangle bounds = key.getBounds();
            int noteIndex = key.getNo() % 12;
            String noteName = noteNames[noteIndex];
            
            if (!key.isChromatic()) {
                g.drawString(noteName, 
                    bounds.x + bounds.width/2 - 4, 
                    bounds.y + bounds.height - 12);
            }
        }
    }
    
    private void paintPedalArea(Graphics g) {
        g.setColor(LayoutConstant.pianoBackgroundColor);
        g.fillRect(0, LayoutConstant.keyFrameHeight, width, LayoutConstant.pedalAreaHeight);
        g.drawImage(pedal.getImage(), pedalPos.x, pedalPos.y, null);
        
        g.setFont(LayoutConstant.instrumentNumberFont);
        g.setColor(LayoutConstant.instrumentNumberColor);
        g.drawString(MusicManager.getInstance().getSynthInstrument() + ". " +
                MusicManager.getInstance().getInstrumentName(),
                LayoutConstant.instrumentNumberLeft,
                LayoutConstant.keyFrameHeight + LayoutConstant.instrumentNumberPadding);
        
        // Показываем текущую октаву
        String octaveInfo = "";
        if (basePitch == 48) octaveInfo = "Октава: C4-C5";
        else if (basePitch == 60) octaveInfo = "Октава: C5-C6";
        else if (basePitch == 72) octaveInfo = "Октава: C6-C7";
        g.drawString(octaveInfo,
                LayoutConstant.octaveNumberLeft,
                LayoutConstant.keyFrameHeight + LayoutConstant.instrumentNumberPadding);
    }
    
    public int getKeyNoHovered(Point point) {
        for (PianoKey key: pianoKeys) {
            if (key.isChromatic())
                if (key.containPoint(point))
                    return key.getNo();
        }
        for (PianoKey key: pianoKeys) {
            if (!key.isChromatic())
                if (key.containPoint(point))
                    return key.getNo();
        }
        return KEY_NOT_FOUND;
    }
    
    public int getPianoWidth() {
        return width;
    }
    
    public int getBasePitch() {
        return basePitch;
    }
    
    // Получить реальную высоту ноты
    public int getRealPitch(int keyNumber) {
        return basePitch + keyNumber;
    }
    
    public void incOctave() {
        if (basePitch < MAX_BASE_PITCH) {
            basePitch += NUM_KEYS_PER_OCTAVE;
            reset();
            repaint();
        }
    }
    
    public void decOctave() {
        if (basePitch > MIN_BASE_PITCH) {
            basePitch -= NUM_KEYS_PER_OCTAVE;
            reset();
            repaint();
        }
    }
    
    private void setCurrentHovered(int no) {
        if (currentHovered != no && currentHovered != KEY_NOT_FOUND) {
            pianoKeys.get(currentHovered).setDown(false);
        }
        currentHovered = no;
    }
    
    public void setRecorder(Recorder recorder) {
        this.recorder = recorder;
    }
    
    public void playKey(int keyNumber) {
        if (keyNumber >= 0 && keyNumber < pianoKeys.size()) {
            pianoKeys.get(keyNumber).setDown(true);
        }
    }
    
    public void releaseKey(int keyNumber) {
        if (keyNumber >= 0 && keyNumber < pianoKeys.size()) {
            pianoKeys.get(keyNumber).setDown(false);
        }
    }
    
    private class PianoMouseMotionListener extends MouseMotionAdapter {
        @Override
        public void mouseMoved(MouseEvent e) {
            setCurrentHovered(getKeyNoHovered(e.getPoint()));
        }
        @Override
        public void mouseDragged(MouseEvent e) {
            mouseMoved(e);
        }
    }
    
    private class PianoMouseListener extends MouseAdapter {
        @Override
        public void mousePressed(MouseEvent e) {}
        @Override
        public void mouseReleased(MouseEvent e) {}
    }
    
    private class PianoViewKeyListener extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            int keyCode = e.getKeyCode();
            
            if (keyCode == LayoutConstant.pedalKey) {
                pedal.setDown(true);
            } else if (keyCode == KeyEvent.VK_LEFT) {
                MusicManager.getInstance().decSynthInstrument();
                repaint();
            } else if (keyCode == KeyEvent.VK_RIGHT) {
                MusicManager.getInstance().incSynthInstrument();
                repaint();
            } else if (keyCode == KeyEvent.VK_UP || keyCode == KeyEvent.VK_PAGE_UP) {
                incOctave();
            } else if (keyCode == KeyEvent.VK_DOWN || keyCode == KeyEvent.VK_PAGE_DOWN) {
                decOctave();
            } else if (keyCode == KeyEvent.VK_ENTER) {
                reset();
                repaint();
            } else {
                if (keyMap.containsKey(keyCode) && activeNotesCount < 3) {
    int keyNum = keyMap.get(keyCode);
    pianoKeys.get(keyNum).setDown(true);
    activeNotesCount++;
    if (recorder != null) {
        recorder.recordNote(keyNum);  
    }
}

            }
        }
        
        @Override
        public void keyReleased(KeyEvent e) {
            int keyCode = e.getKeyCode();
            if (keyCode == LayoutConstant.pedalKey) {
                pedal.setDown(false);
            } else if (keyMap.containsKey(keyCode)) {
                int keyNum = keyMap.get(keyCode);
                pianoKeys.get(keyNum).setDown(false);
                if (activeNotesCount > 0) {
                    activeNotesCount--;
                }
            }
        }
    }
    
    private class PianoPianoKeyListener implements PianoKeyListener {
        public void pianoKeyNeedsRedraw(PianoKey pianoKey) {
            repaint();
        }
    }
    
    private class PianoPedalListener implements PedalListener {
        public void pedalNeedsRedraw(Pedal pedal) {
            repaint();
        }
    }
}