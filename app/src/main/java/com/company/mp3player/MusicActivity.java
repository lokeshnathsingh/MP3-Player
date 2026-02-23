package com.company.mp3player;

import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.provider.MediaStore;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.IOException;
import java.util.ArrayList;

public class MusicActivity extends AppCompatActivity {

    private Button buttonPause;
    private Button buttonNext;
    private Button buttonPrevious;

    private TextView textViewFileName,textViewProgress,textViewTotalTime;

    private SeekBar seekBarVolume,seekBarMusic;

    String title,filePath;
    int position;
    ArrayList<String> list;
    private MediaPlayer mediaPlayer;
    int totalTime;
    Runnable runnable;
    Handler handler;
    private Animation animation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_music);

        buttonPause = findViewById(R.id.buttonPause);
        buttonNext = findViewById(R.id.buttonNext);
        buttonPrevious = findViewById(R.id.buttonPrevious);

        textViewFileName = findViewById(R.id.textViewFileName);
        textViewProgress = findViewById(R.id.textViewProgress);
        textViewTotalTime = findViewById(R.id.textViewTotalTime);

        seekBarMusic = findViewById(R.id.musicSeekBar);
        seekBarVolume = findViewById(R.id.volumeSeekBar);

        animation= AnimationUtils.loadAnimation(MusicActivity.this,R.anim.translate_animation);
        textViewFileName.setAnimation(animation);


        title = getIntent().getStringExtra("title");
        filePath = getIntent().getStringExtra("filepath");
        position = getIntent().getIntExtra("position",0);
        list = getIntent().getStringArrayListExtra("list");

        textViewFileName.setText(title);

        String uriString = getIntent().getStringExtra("filePath");
        Uri audioUri = Uri.parse(uriString);

        MediaPlayer mediaPlayer = new MediaPlayer();
        try {
            mediaPlayer.setDataSource(this, audioUri);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        try {
            mediaPlayer.prepare();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        mediaPlayer.start();


        buttonPrevious.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                mediaPlayer.reset();
                if(position == 0) {
                    position = list.size() - 1;
                }else {
                    position--;

                    String newFilePath = list.get(position);
                    try {
                        mediaPlayer.setDataSource(newFilePath);
                        mediaPlayer.prepare();
                        mediaPlayer.start();
                        buttonPause.setBackgroundResource(R.drawable.pause);
                         String newTitle = newFilePath.substring(newFilePath.lastIndexOf("/") + 1);
                        textViewFileName.setText(newTitle);
                        textViewFileName.clearAnimation();
                        textViewFileName.startAnimation(animation);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        });

        buttonPause.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(mediaPlayer.isPlaying()){
                    mediaPlayer.pause();
                    buttonPause.setBackgroundResource(R.drawable.play);
                }else{
                    mediaPlayer.start();
                    buttonPause.setBackgroundResource(R.drawable.pause);
                }
            }
        });

        buttonNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mediaPlayer.reset();
                if(position == list.size() - 1) {
                    position = 0;
                }else {
                    position++;

                    String newFilePath = list.get(position);
                    try {
                        mediaPlayer.setDataSource(newFilePath);
                        mediaPlayer.prepare();
                        mediaPlayer.start();
                        buttonPause.setBackgroundResource(R.drawable.pause);
                        String newTitle = newFilePath.substring(newFilePath.lastIndexOf("/") + 1);
                        textViewFileName.setText(newTitle);
                        textViewFileName.clearAnimation();
                        textViewFileName.startAnimation(animation);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        });

        seekBarVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if(fromUser){
                    seekBarVolume.setProgress(progress);
                    mediaPlayer.setVolume(progress/100f,progress/100f);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });

        seekBarMusic.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if(fromUser){
                    mediaPlayer.seekTo(progress);
                    seekBarMusic.setProgress(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });

        handler = new Handler();

        runnable = new Runnable() {
            @Override
            public void run() {

                totalTime = mediaPlayer.getDuration();
                seekBarMusic.setMax(totalTime);
                int currentPosition = mediaPlayer.getCurrentPosition();
                seekBarMusic.setProgress(currentPosition);
                handler.postDelayed(runnable,1000);

                String elapsedTime = createTimeLabel(currentPosition);
                String lastTime = createTimeLabel(totalTime);
                textViewProgress.setText(elapsedTime);
                textViewTotalTime.setText(lastTime);
            if(elapsedTime.equals(lastTime)){
                mediaPlayer.reset();
                if(position == list.size() - 1) {
                    position = 0;
                }else {
                    position++;

                    String newFilePath = list.get(position);
                    try {
                        mediaPlayer.setDataSource(newFilePath);
                        mediaPlayer.prepare();
                        mediaPlayer.start();
                        buttonPause.setBackgroundResource(R.drawable.pause);
                        String newTitle = newFilePath.substring(newFilePath.lastIndexOf("/") + 1);
                        textViewFileName.setText(newTitle);
                        textViewFileName.clearAnimation();
                        textViewFileName.startAnimation(animation);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            }
        };

        handler.post(runnable);

    }

    public String createTimeLabel(int currentPosition) {
    String timeLabel;
    int min = currentPosition / 1000 / 60;
    int sec = currentPosition / 1000;
    if(sec<10){
        timeLabel = min + ":0" + sec;
    }else{
        timeLabel = min + ":" + sec;
    }    return timeLabel;
    }

}