package com.example.todo2;

import android.content.Intent;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
public class ToDoItemAdapter extends RecyclerView.Adapter<ToDoItemAdapter.ViewHolder> {

    private List<ToDoItem> todoList;
    private OnItemDeleteListener deleteListener;

    public ToDoItemAdapter(List<ToDoItem> todoList) {
        this.todoList = todoList;
    }
    public interface OnItemDeleteListener {
        void onItemDelete(int id, int position);
    }
    public void setOnItemDeleteListener(OnItemDeleteListener listener) {
        this.deleteListener = listener;
    }
    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView nameText, pointText, deleteText;
        CheckBox checkBox;
        public ViewHolder(View view) {
            super(view);
            nameText = view.findViewById(R.id.text_name);
            pointText = view.findViewById(R.id.text_point);
            deleteText = view.findViewById(R.id.text_delete);
            checkBox = view.findViewById(R.id.checkbox_done);
        }
    }
    public void updateList(List<ToDoItem> newList) {
        todoList = newList;
        notifyDataSetChanged();
    }

    @Override
    public ToDoItemAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.todo_item_layout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        ToDoItem item = todoList.get(position);

        holder.nameText.setText(item.getName());
        holder.pointText.setText("Points: " + item.getPoint());
        holder.checkBox.setChecked(item.isDone());

        // Set the checkbox state based on the item's done status
        if (item.isDone()) {
            holder.nameText.setPaintFlags(holder.nameText.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.nameText.setPaintFlags(holder.nameText.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
        }

        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            item.setDone(isChecked);

            // Update the visual again when checkbox changes
            if (isChecked) {
                holder.nameText.setPaintFlags(holder.nameText.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            } else {
                holder.nameText.setPaintFlags(holder.nameText.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            }
        });

        holder.deleteText.setOnClickListener(v -> {
//            todoList.remove(position);
//            notifyItemRemoved(position);
//            notifyItemRangeChanged(position, todoList.size());
//
//            if(holder.itemView.getContext() instanceof MainActivity){
//                ((MainActivity) holder.itemView.getContext()).saveList();
//            }

            if (deleteListener != null) {
                deleteListener.onItemDelete(todoList.get(position).getId(), position);
            }
        });

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(holder.itemView.getContext(), CreateActivity.class);
            intent.putExtra("editItem", todoList.get(position));
            intent.putExtra("editIndex", position);
            holder.itemView.getContext().startActivity(intent);
        });

    }
    @Override
    public int getItemCount() {
        return todoList.size();
    }
}
