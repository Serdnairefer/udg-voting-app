package com.example.poll;

import androidx.appcompat.app.AppCompatActivity;

import android.graphics.Color;
import android.os.Bundle;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.*;

public class ResultsActivity extends AppCompatActivity {

    private BarChart barChart;
    private FirebaseFirestore db;
    private List<String> candidates;
    int[] customColors = new int[] {
            Color.parseColor("blue"),
            Color.parseColor("yellow"),
            Color.parseColor("purple")
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_results);

        barChart = findViewById(R.id.barChart);
        db = FirebaseFirestore.getInstance();
        listenForVoteUpdates();
    }

    private void listenForVoteUpdates() {
        db.collection("votes").addSnapshotListener((snapshots, e) -> {
        if (e != null || snapshots == null) {
            return;
        }
        Map<String, Integer> voteCounts = new HashMap<>();
        for (DocumentSnapshot doc : snapshots.getDocuments()) {
            String candidate = doc.getString("candidate");
            if (candidate != null) {
                voteCounts.put(candidate, voteCounts.getOrDefault(candidate, 0) + 1);
            }
        }
        updateBarChart(voteCounts);
        });
    }

    private void updateBarChart(Map<String, Integer> voteCounts) {
        List<BarEntry> entries = new ArrayList<>();
        candidates = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();

        int index = 0;
        for (Map.Entry<String, Integer> entry : voteCounts.entrySet()) {
            candidates.add(entry.getKey());
            switch (candidates.get(index)) {
                case "Planilla Morada":
                    colors.add(customColors[2]);
                    break;
                case "Planilla Amarilla":
                    colors.add(customColors[1]);
                    break;
                case "Planilla Azul":
                    colors.add(customColors[0]);
                    break;
            }
            entries.add(new BarEntry(index, entry.getValue()));
            index++;
        }

        BarDataSet dataSet = new BarDataSet(entries, "Votos");
        dataSet.setColors(colors);
        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.4f); // bar width
        barData.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.valueOf((int) value);
            }
        });
        barChart.setData(barData);
        barChart.setFitBars(true);
        barChart.getDescription().setEnabled(false);
        XAxis xAxis = barChart.getXAxis();
        YAxis yAxis = barChart.getAxisLeft();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(candidates));
        xAxis.setGranularity(1f);
        yAxis.setGranularity(1f);
        yAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.valueOf((int) value);
            }
        });
        barChart.getAxisRight().setEnabled(false);
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        barChart.invalidate(); // refresh chart
    }
}
