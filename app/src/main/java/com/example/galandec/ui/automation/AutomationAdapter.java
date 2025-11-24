package com.example.galandec.ui.automation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Switch;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.galandec.R;
import java.util.ArrayList;
import java.util.List;

public class AutomationAdapter extends RecyclerView.Adapter<AutomationAdapter.SceneViewHolder> {

    private List<AutomationViewModel.AutomationScene> scenes;

    public AutomationAdapter(List<AutomationViewModel.AutomationScene> scenes) {
        this.scenes = scenes != null ? scenes : new ArrayList<>();
    }

    @NonNull
    @Override
    public SceneViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_automation_scene, parent, false);
        return new SceneViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SceneViewHolder holder, int position) {
        AutomationViewModel.AutomationScene scene = scenes.get(position);
        holder.bind(scene, position);
    }

    @Override
    public int getItemCount() {
        return scenes.size();
    }

    public void updateScenes(List<AutomationViewModel.AutomationScene> newScenes) {
        this.scenes = newScenes != null ? newScenes : new ArrayList<>();
        notifyDataSetChanged();
    }

    static class SceneViewHolder extends RecyclerView.ViewHolder {
        private TextView textViewSceneName;
        private TextView textViewSceneDescription;
        private Switch switchSceneEnabled;

        public SceneViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewSceneName = itemView.findViewById(R.id.textViewSceneName);
            textViewSceneDescription = itemView.findViewById(R.id.textViewSceneDescription);
            switchSceneEnabled = itemView.findViewById(R.id.switchSceneEnabled);
        }

        public void bind(AutomationViewModel.AutomationScene scene, int position) {
            textViewSceneName.setText(scene.getName());
            textViewSceneDescription.setText(scene.getDescription());
            switchSceneEnabled.setChecked(scene.isEnabled());

            switchSceneEnabled.setOnCheckedChangeListener((buttonView, isChecked) -> {
                scene.setEnabled(isChecked);
                // Здесь можно добавить логику для сохранения состояния
            });
        }
    }
} 