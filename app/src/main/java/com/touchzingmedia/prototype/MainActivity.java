package com.touchzingmedia.prototype;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.content.res.AssetManager;
import android.media.MediaPlayer;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import com.arthenica.mobileffmpeg.ExecuteCallback;
import com.arthenica.mobileffmpeg.FFmpeg;
import com.arthenica.mobileffmpeg.FFmpegExecution;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Objects;

public class MainActivity extends AppCompatActivity {
    private VideoView videoView;
    private TextView textView;
    private TextView ffmpegTextView;
    private Button downloadButton;
    private Button shareButton;
    private Handler handler;
    private Runnable runnable;
    private FFmpeg ffmpeg;

    private CharSequence text;
    private int index;
    private long delay = 500;
    private String[] c;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Objects.requireNonNull(getSupportActionBar()).hide();

        videoView = findViewById(R.id.videoView);
        String inputPath = "android.resource://" + getPackageName() + "/" + R.raw.nature;
        Uri uri = Uri.parse(inputPath);
        videoView.setVideoURI(uri);
        videoView.start();

        videoView.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
            @Override
            public void onPrepared(MediaPlayer mp) {
                mp.setLooping(true);
            }
        });

        textView = findViewById(R.id.textView);
        handler = new Handler();
        runnable = new Runnable() {
            @Override
            public void run() {
                textView.setText(text.subSequence(0, index++));
                if (index >= text.length()) {
                    index = 0;
                }
                handler.postDelayed(runnable, delay);
            }
        };

//        s = "this is sample text "
//
//        for(s.length)
//        {b = 25
//                c =0.2
//           d.append("a b c asjfsdfudfjdj")
//            "drawtext=fontsize=50:fontcolor=White:fontfile='/Windows/Fonts/arial.ttf':text='$s.get(i)':x=(w-text_w)/2-$b:y=(h-text_h)/2:enable='gte(t,$c)'"
//            "drawtext=fontsize=50:fontcolor=White:fontfile='/Windows/Fonts/arial.ttf':text='S.get()':x=(w-text_w)/2:y=(h-text_h)/2:enable='gte(t,$c)'"
//            "drawtext=fontsize=50:fontcolor=White:fontfile='/Windows/Fonts/arial.ttf':text='i':x=(w-text_w)/2+25:y=(h-text_h)/2:enable='gte(t,0.6)'"
//        }



        setCharacterDelay(150);

        ArrayList<String> quotes = new ArrayList<>();
        quotes.add("You should be very kind");
        quotes.add("Hello this is a very beautiful world");
        quotes.add("Be confident in your decisions");
        quotes.add("Life is not a race");
        quotes.add("Prevention is better than cure");

        String[] splitQuotes = quotes.get(0).split(" ");
        String animateText = "";
        for (String demo: splitQuotes) {
            Log.d("splitQuotes", demo);
        }
        for (String splitQuote : splitQuotes) {
            animateText += splitQuote + " \n";
        }
        Log.d("ANIMATETEXT", animateText);
        animateText(animateText);

        String finalCommand = "";
        String command = "";
        int position = 0;
        double time = 0.5;
        int j = 0;
        while (j < splitQuotes.length) {
            if (j == splitQuotes.length - 1) {
                command = "drawtext=fontsize=50:fontcolor=Black:fontfile='/system/fonts/Roboto-Regular.ttf':text='" + splitQuotes[j] + "':x=(w-text_w)/2:y=(h-text_h)/2+" + position + ":enable='gte(t," + time +")'";
            } else {
                command = "drawtext=fontsize=50:fontcolor=Black:fontfile='/system/fonts/Roboto-Regular.ttf':text='" + splitQuotes[j] + "':x=(w-text_w)/2:y=(h-text_h)/2+" + position + ":enable='gte(t," + time +")',";
            }
            finalCommand += command;
            position += 60;
            time = time + 0.5;
            j++;
        }
        Log.d("FINAL COMMAND", finalCommand);

        c = new String[]{"-i",
                Environment.getExternalStorageDirectory().getPath() + "/Prototype/nature.mp4",
                "-vf",
                "[in]" + finalCommand + "[out]",
                "-y",
                Environment.getExternalStorageDirectory().getPath() + "/Prototype/natureFromPrototype.mp4"};

        downloadButton = findViewById(R.id.downloadButton);
        downloadButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                downloadVideo();
            }
        });

        shareButton = findViewById(R.id.shareButton);
        shareButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                downloadVideo();
                String path = Environment.getExternalStorageDirectory().getAbsolutePath() + "/Prototype/natureFromPrototype.mp4";
//                ContentValues values = new ContentValues(4);
//                values.put(MediaStore.Video.VideoColumns.DATE_ADDED, System.currentTimeMillis() / 1000);
//                values.put(MediaStore.Video.Media.MIME_TYPE, "video/mp4");
//                values.put(MediaStore.Video.Media.DATA, path);
//
//                ContentResolver contentResolver = getApplicationContext().getContentResolver();
//                Uri videoUri = contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values);

                Uri videoUri = FileProvider.getUriForFile(getApplicationContext(), "com.touchzingmedia.prototype.provider", new File(path));

                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setType("video/*");
                intent.putExtra(Intent.EXTRA_STREAM, videoUri);
                startActivity(intent);
            }
        });
    }

    private void copyAssets(String fileName) {
        String dirPath = Environment.getExternalStorageDirectory().getAbsolutePath() + "/Prototype";
        File dir = new File(dirPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        AssetManager assetManager = getAssets();
        InputStream in = null;
        OutputStream out = null;
        try {
            in = assetManager.open(fileName);
            File outFile = new File(dirPath, fileName);
            out = new FileOutputStream(outFile);
            copyFile(in, out);
            Toast.makeText(this, "Saved!", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed", Toast.LENGTH_SHORT).show();
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (out != null) {
                try {
                    out.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void copyFile(InputStream in, OutputStream out) throws IOException {
        byte[] buffer = new byte[1024];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }
    }

    private void ffmpegMethod(String[] c) {
        FFmpeg.executeAsync(c, new ExecuteCallback() {
            @Override
            public void apply(long executionId, int returnCode) {
                Log.d("hello", "return " + returnCode);
                Log.d("hello", "executionId " + executionId);
                Log.d("hello", "FFMPEG " + new FFmpegExecution(executionId, c));
            }
        });
    }

    public void animateText(CharSequence text) {
        this.text = text;
        index = 0;

        textView.setText("");
        handler.removeCallbacks(runnable);
        handler.postDelayed(runnable, delay);
    }

    private void downloadVideo() {
        copyAssets("nature.mp4");
        ffmpegMethod(c);
    }

    public void setCharacterDelay(long millis) {
        delay = millis;
    }

    @Override
    protected void onResume() {
        videoView.resume();
        super.onResume();
    }

    @Override
    protected void onRestart() {
        videoView.start();
        super.onRestart();
    }

    @Override
    protected void onPause() {
        videoView.suspend();
        File file = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/Prototype/nature.mp4");
        if (file.exists()) {
            file.delete();
        }
        File file2 = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/Prototype/natureFromPrototype.mp4");
        MediaScannerConnection.scanFile(MainActivity.this, new String[] {file2.getPath()}, new String[] {"video/mp4"}, null);
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        videoView.stopPlayback();
        super.onDestroy();
    }
}