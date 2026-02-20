package com.example.smd_8a_s26_5;

import android.Manifest;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.telephony.SmsManager;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
public class MainActivity extends AppCompatActivity {

    final  int CAMERA_REQUEST_CODE = 1;
    final  int SMS_REQUEST_CODE = 2;
    ImageView ivProfilePic;
    Button btnSendMsg, btnSetProfilePic;
    ActivityResultLauncher<Intent> cameraLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        init();

        btnSetProfilePic.setOnClickListener((v)->{
            checkCameraPermissions();
        });
        btnSendMsg.setOnClickListener((v)->{
            checkMessagePermissions();
        });

    }

    private void checkMessagePermissions() {
        if(ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED)
        {
            openMessageDialog();
        }
        else
        {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.SEND_SMS}, SMS_REQUEST_CODE);
        }

    }

    private void checkCameraPermissions() {

        if(ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED)
        {
            openCamera();
        }
        else
        {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_REQUEST_CODE);
        }

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if(requestCode == CAMERA_REQUEST_CODE)
        {
            if(grantResults.length>0 && grantResults[0]==PackageManager.PERMISSION_GRANTED)
            {
                openCamera();
            }
            else
            {
                Toast.makeText(this, "Give Camera Permission", Toast.LENGTH_SHORT).show();
            }
        }

        if(requestCode == SMS_REQUEST_CODE)
        {
            if(grantResults.length>0 && grantResults[0]==PackageManager.PERMISSION_GRANTED)
            {
                openMessageDialog();
            }
            else
            {
                Toast.makeText(this, "Give Message Permission", Toast.LENGTH_SHORT).show();
            }
        }


    }

    private void openMessageDialog() {
        View v = LayoutInflater.from(this).inflate(R.layout.msg_dialog_design, null);
        EditText etPhone = v.findViewById(R.id.etPhoneNumber);
        EditText etMessage = v.findViewById(R.id.etMessage);

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle("Send Message")
                .setView(v)
                .setPositiveButton("Send", (a, b)->{
                    String phone = etPhone.getText().toString().trim();
                    String msg = etMessage.getText().toString().trim();

                    SmsManager.getDefault()
                            .sendTextMessage(phone, null, msg, null, null);

                })
                .setNegativeButton("Cancel", (a, b)->{});

        builder.create().show();

    }

    private void openCamera() {
        Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraLauncher.launch(i);
    }

    private void init()
    {
        ivProfilePic = findViewById(R.id.ivProfilePic);
        btnSendMsg = findViewById(R.id.btnSendMsg);
        btnSetProfilePic = findViewById(R.id.btnSetProfilePic);

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                (result)->{
                   Bitmap bitImage = (Bitmap) result.getData().getExtras().get("data");
                   ivProfilePic.setImageBitmap(bitImage);
                }
        );

    }
}