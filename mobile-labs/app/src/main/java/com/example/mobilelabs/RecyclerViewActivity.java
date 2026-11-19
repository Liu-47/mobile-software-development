package com.example.mobilelabs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * 实验三 · 任务5：使用 RecyclerView 实现列表视图效果。
 * <p>
 * 用实验三的动物图片资源，列表项包含图片与名称；通过 RecyclerView + Adapter + ViewHolder 展示。
 * 单击某一项的名称会新增一条同样动物的记录并立即刷新列表（notifyItemInserted），
 * 滚动、点击对象、更新后位置都不会错位。
 */
public class RecyclerViewActivity extends AppCompatActivity {

    /** 动物名称，与图片一一对应 */
    private static final String[] NAMES = {"Lion", "Tiger", "Monkey", "Dog", "Cat", "Elephant"};
    private static final int[] PHOTOS = {
            R.drawable.img_lion,
            R.drawable.img_tiger,
            R.drawable.img_monkey,
            R.drawable.img_dog,
            R.drawable.img_cat,
            R.drawable.img_elephant
    };

    /** 数据模型：一条记录 = 名称 + 图片资源 id */
    private static class Animal {
        final String name;
        final int photoRes;

        Animal(String name, int photoRes) {
            this.name = name;
            this.photoRes = photoRes;
        }
    }

    private final List<Animal> animals = new ArrayList<>();
    private AnimalAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recycler);
        // 标题由 Manifest 的 android:label 指定（不要调用 setTitle，会挤压状态栏）

        // 初始数据
        for (int i = 0; i < NAMES.length; i++) {
            animals.add(new Animal(NAMES[i], PHOTOS[i]));
        }

        adapter = new AnimalAdapter();
        RecyclerView recyclerView = findViewById(R.id.rvAnimals);
        // 必须设置 LayoutManager，否则 RecyclerView 什么都不显示
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        recyclerView.setAdapter(adapter);
    }

    /** 适配器：负责把数据绑到 ViewHolder 上 */
    private class AnimalAdapter extends RecyclerView.Adapter<AnimalAdapter.AnimalHolder> {

        @NonNull
        @Override
        public AnimalHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_animal_recycler, parent, false);
            return new AnimalHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull AnimalHolder holder, int position) {
            Animal animal = animals.get(position);
            holder.ivAnimal.setImageResource(animal.photoRes);
            holder.tvName.setText(animal.name);
            holder.tvNo.setText(getString(R.string.lab3_t5_index, position + 1));

            // 点击名称（整段文字行）：新增一条同样的记录，并立即通知列表刷新
            holder.tvName.setOnClickListener(v -> insertAfter(holder.getBindingAdapterPosition()));
            holder.itemView.setOnClickListener(v -> insertAfter(holder.getBindingAdapterPosition()));
        }

        @Override
        public int getItemCount() {
            return animals.size();
        }

        /** ViewHolder：缓存列表项里的控件，避免每次 bind 都 findViewById */
        class AnimalHolder extends RecyclerView.ViewHolder {
            final ImageView ivAnimal;
            final TextView tvName;
            final TextView tvNo;

            AnimalHolder(@NonNull View itemView) {
                super(itemView);
                ivAnimal = itemView.findViewById(R.id.ivAnimal);
                tvName = itemView.findViewById(R.id.tvAnimalName);
                tvNo = itemView.findViewById(R.id.tvAnimalNo);
            }
        }
    }

    /**
     * 在点击位置的下一行插入一条同样的记录。
     *
     * @param position 被点击项的位置；RecyclerView 回收复用后可能返回 NO_POSITION，需要判空
     */
    private void insertAfter(int position) {
        if (position == RecyclerView.NO_POSITION || position >= animals.size()) {
            return;
        }
        Animal source = animals.get(position);
        animals.add(position + 1, new Animal(source.name, source.photoRes));
        // 用 notifyItemInserted 只刷新插入那一段，比 notifyDataSetChanged 更平滑、更不容易错位
        adapter.notifyItemInserted(position + 1);
        adapter.notifyItemRangeChanged(position + 1, animals.size() - position - 1);

        Toast.makeText(this, getString(R.string.lab3_t5_added, source.name), Toast.LENGTH_SHORT).show();
    }
}
