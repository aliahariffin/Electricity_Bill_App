package com.example.electricitybillapp;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.w3c.dom.Text;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        setTitle("About");

        //update information
        TextView textStudentName = findViewById(R.id.textStudentName);
        TextView textStudentId = findViewById(R.id.textStudentId);
        TextView textCourse = findViewById(R.id.textCourse);
        TextView textGitHubLink = findViewById(R.id.textGitHubLink);

        textStudentName.setText("Nur Aliah Ariffin");
        textStudentId.setText("Student ID: 2025137263");
        textCourse.setText("Course: ICT602 - Mobile Technology and Development");
        textGitHubLink.setText("https://github.com/aliahariffin");
    }
}
