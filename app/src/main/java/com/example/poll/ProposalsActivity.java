package com.example.poll;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.TextView;


import java.util.ArrayList;

public class ProposalsActivity extends AppCompatActivity {

    private GridView gridView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_proposals);
        gridView = findViewById(R.id.grid_view);
        ArrayList<Model> list = new ArrayList<>();
        Model planilla_1 = new Model("Planilla Amarilla", Color.YELLOW);
        Model planilla_2 = new Model("Planilla Azul", Color.BLUE);
        Model planilla_3 = new Model("Planilla Morada", Color.rgb(100, 0, 100));

        list.add(planilla_1);
        list.add(planilla_2);
        list.add(planilla_3);

        GridViewAdapter adapter = new GridViewAdapter(this, list);
        gridView.setAdapter(adapter);

        AdapterView.OnItemClickListener candidateListener = new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                TextView planilla = view.findViewById(R.id.text_view);
                String selectedPdf = "";
                switch(String.valueOf(planilla.getText())) {
                    case "Planilla Azul":
                        selectedPdf = "Azul.pdf";
                        break;
                    case "Planilla Morada":
                        selectedPdf = "Morada.pdf";
                        break;
                    case "Planilla Amarilla":
                        selectedPdf = "Amarilla.pdf";
                        break;
                }
                Intent intent = new Intent(ProposalsActivity.this, PDFActivity.class);
                intent.putExtra("pdfFile", selectedPdf);
                startActivity(intent);
            }
        };
        gridView.setOnItemClickListener(candidateListener);
    }
}