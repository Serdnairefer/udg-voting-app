package com.example.poll;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

public class GridViewAdapter extends ArrayAdapter<Model> {

    public GridViewAdapter(Context context, ArrayList<Model> list) {
        super(context, 0, list);
    }

    @NotNull
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View itemView = convertView;
        if (itemView == null) {
            String posicion = String.valueOf(position);
            itemView = LayoutInflater.from(getContext()).inflate(R.layout.card_item, parent, false);
            Log.d("TESTEO",posicion);
        }

        Model model = getItem(position);

        TextView textView = itemView.findViewById(R.id.text_view);
        ImageView imageView = itemView.findViewById(R.id.image_view);

        if (model != null) {
            textView.setText(model.getName());
            imageView.setColorFilter(model.getImage());
        }
        return itemView;
    }
}