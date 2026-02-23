package com.company.mp3player;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MusicAdapter extends RecyclerView.Adapter<MusicAdapter.MusicViewHolder>{
    ArrayList<String> list;
    Context mContext;

    public MusicAdapter(Context context, ArrayList<String> list) {
        this.mContext = context;
        this.list = list;
    }

    @NonNull
    @Override
    public MusicViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.music, parent, false);
        MusicViewHolder holder = new MusicViewHolder(view);
        return new MusicViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull MusicViewHolder holder, int position) {
        final String filePath = list.get(position);
        Log.e("filePath", filePath);

        // Extract filename from path
        final String title = filePath.substring(filePath.lastIndexOf("/") + 1);
        holder.textViewFileName.setText(title);

        holder.cardView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(mContext, MusicActivity.class);
                intent.putExtra("title", title);
                intent.putExtra("filePath", filePath);
                intent.putExtra("position", holder.getAdapterPosition());
                intent.putStringArrayListExtra("list", new ArrayList<>(list));
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                mContext.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class MusicViewHolder extends RecyclerView.ViewHolder {
        private TextView textViewFileName;
        private CardView cardView;

        public MusicViewHolder(@NonNull View itemView) {
            super(itemView);
        textViewFileName = itemView.findViewById(R.id.textViewFileName);
        cardView = itemView.findViewById(R.id.cardView);

        }
    }
}
