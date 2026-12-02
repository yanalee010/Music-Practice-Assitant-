import javax.sound.midi.*;
import java.io.File;
import java.io.IOException;

public class MIDIDatasetGenerator {
    private static final int RESOLUTION = 480;
    private static final int TEMPO = 500000;
    private static final int VELOCITY = 80;
    private static final int NOTE_DURATION = 360;
    
    private static final int[] MELODY = {60, 62, 64, 65, 67, 69, 71, 72};

    private static void addTempo(Track track) throws InvalidMidiDataException {
        MetaMessage tempoMessage = new MetaMessage();

        byte[] tempoData = {
            (byte) (TEMPO >> 16),
            (byte) (TEMPO >> 8),
            (byte) TEMPO 
        };
        tempoMessage.setMessage(0x51, tempoData, 3);

        track.add(new MidiEvent(tempoMessage, 0));
    }

    private static void addNote(Track track, int pitch, long startTick) throws InvalidMidiDataException {
        ShortMessage noteOn = new ShortMessage();

        noteOn.setMessage(ShortMessage.NOTE_ON, 0, pitch, VELOCITY);
        
        track.add(new MidiEvent(noteOn, startTick));
        ShortMessage noteOff= new ShortMessage();
        noteOff.setMessage(ShortMessage.NOTE_OFF, 0, pitch, 0);
        track.add(new MidiEvent(noteOff, startTick + NOTE_DURATION));
    }

    private static void generateMIDI(String fileName, int[] pitches, long[] onsetTicks) throws InvalidMidiDataException, IOException {
        
        if(pitches.length != onsetTicks.length) {
            throw new IllegalArgumentException("Pitches and onset ticks must have equal lengths.");
        }

        Sequence sequence = new Sequence(Sequence.PPQ, RESOLUTION);

        Track track = sequence.createTrack();
        addTempo(track);

        for (int i = 0; i < pitches.length; i++) {
            addNote(track, pitches[i], onsetTicks[i]);
        }

        File directory = new File("midi");

        if(!directory.exists()&& !directory.mkdirs()) {
            throw new IOException("Could not create MIDI directory.");
        }
        File output = new File(directory, fileName);

        MidiSystem.write(sequence, 0, output);
        System.out.println("Generated: " + fileName);
    }

    private static long[] generateRegularTiming(int noteCount, int interval){
        long[] timing = new long[noteCount];

        for(int i = 0; i < noteCount; i++) {
            timing[i] = (long) i * interval;
        }
        return timing;
    }

    public static void generateDataset() throws InvalidMidiDataException, IOException {
        long[] referenceTiming = generateRegularTiming(MELODY.length, 480);

        generateMIDI("01_reference.mid", MELODY, referenceTiming);

        generateMIDI("02_identical.mid", MELODY, referenceTiming);

        generateMIDI("03_slightly_slow.mid", MELODY, generateRegularTiming(MELODY.length, 528));
        
        generateMIDI("04_slightly_fast.mid", MELODY, generateRegularTiming(MELODY.length, 432));

        generateMIDI("05_uneven_timing.mid", MELODY, new long[]{0,420,1050,1350,2100,2300,3100,3500});

        generateMIDI("06_early_notes.mid", MELODY, new long[]{0,400,880,1360,1840,2320,2800,3280});

        generateMIDI("07_late_notes.mid", MELODY, new long[]{0,560,1040,1520,2000,2480,2960,3440});

        generateMIDI("08_missing_note.mid", new int[]{60,62,64,67,69,71,72}, new long[]{0,480,960,1920,2400,2880,3360});

        generateMIDI("09_extra_note.mid", new int[]{60,62,64,65,66,67,69,71,72}, new long[]{0,480,960,1440,1680,1920,2400,2880,3360});

        generateMIDI("10_large_timing_errors.mid", MELODY, new long[]{0,800,1100,2000,2200,3200,3700,4500});

        System.out.println("\nAll 10 MIDI files generated successfully.");
    }
    public static void main(String[] args) {
        try{
            generateDataset();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
