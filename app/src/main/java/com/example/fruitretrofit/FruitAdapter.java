package com.example.fruitretrofit;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FruitAdapter extends RecyclerView.Adapter<FruitAdapter.FruitViewHolder> {

    private List<Fruity> fruitList;
    private Context context;
    private OnFruitClickListener listener;

    // Mapa de frutas a emojis/recursos
    private static final Map<Integer, String> FRUIT_EMOJIS = new HashMap<>();
    static {
        FRUIT_EMOJIS.put(6, "🍎");
        FRUIT_EMOJIS.put(72, "🍏");
        FRUIT_EMOJIS.put(35, "🍑");
        FRUIT_EMOJIS.put(84, "🥑");
        FRUIT_EMOJIS.put(1, "🍌");
        FRUIT_EMOJIS.put(64, "🔵");
        FRUIT_EMOJIS.put(33, "🔵");
        FRUIT_EMOJIS.put(9, "🍒");
        FRUIT_EMOJIS.put(87, "🔴");
        FRUIT_EMOJIS.put(60, "🥥");
        FRUIT_EMOJIS.put(68, "🥥");
        FRUIT_EMOJIS.put(81, "🍇");
        FRUIT_EMOJIS.put(37, "🍐");
        FRUIT_EMOJIS.put(66, "🥝");
        FRUIT_EMOJIS.put(85, "🥝");
        FRUIT_EMOJIS.put(26, "🍋");
        FRUIT_EMOJIS.put(44, "🍋");
        FRUIT_EMOJIS.put(65, "🍒");
        FRUIT_EMOJIS.put(67, "🍒");
        FRUIT_EMOJIS.put(27, "🥭");
        FRUIT_EMOJIS.put(99, "🥭");
        FRUIT_EMOJIS.put(41, "🍈");
        FRUIT_EMOJIS.put(95, "🍈");
        FRUIT_EMOJIS.put(82, "🍇");
        FRUIT_EMOJIS.put(2, "🍊");
        FRUIT_EMOJIS.put(42, "🧡");
        FRUIT_EMOJIS.put(70, "💜");
        FRUIT_EMOJIS.put(86, "🍑");
        FRUIT_EMOJIS.put(4, "🍐");
        FRUIT_EMOJIS.put(52, "🍊");
        FRUIT_EMOJIS.put(101, "🍊");
        FRUIT_EMOJIS.put(10, "🍍");
        FRUIT_EMOJIS.put(71, "🍑");
        FRUIT_EMOJIS.put(79, "🍎");
        FRUIT_EMOJIS.put(23, "🍓");
        FRUIT_EMOJIS.put(3, "🍓");
        FRUIT_EMOJIS.put(77, "🍊");
        FRUIT_EMOJIS.put(5, "🍅");
        FRUIT_EMOJIS.put(25, "🍉");
    }

    public interface OnFruitClickListener {
        void onEditClick(Fruity fruit);
    }

    public FruitAdapter(Context context, List<Fruity> fruitList, OnFruitClickListener listener) {
        this.context = context;
        this.fruitList = fruitList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public FruitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_fruit, parent, false);
        return new FruitViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FruitViewHolder holder, int position) {
        Fruity fruit = fruitList.get(position);

        holder.tvEmoji.setText(getFruitEmoji(fruit.getId()));
        // Nombre
        holder.tvName.setText(fruit.getName());
        holder.tvId.setText(String.format("Id: %d", fruit.getId()));

        // Familia y orden
        holder.tvFamily.setText("Familia: " + fruit.getFamily());
        holder.tvOrder.setText("Género: " + fruit.getGenus() + " | Orden: " + fruit.getOrder());
        // Nutrición resumida
        if (fruit.getNutritions() != null) {
            Nutrition n = fruit.getNutritions();
            String nutrition = String.format(
                    "🔥 %d cal | 🍞 %.1fg carbs | 💪 %.1fg prot | \uD83C\uDF54 %.1fg grasa | 🍬 %.1fg azúcar",
                    n.getCalories(),
                    n.getCarbohydrates(),
                    n.getProtein(),
                    n.getFat(),
                    n.getSugar()
            );
            holder.tvNutrition.setText(nutrition);
        }

        // Mostrar icono si tiene edición local
        if (fruit.hasLocalEdit()) {
            holder.imgLocalEdit.setVisibility(View.VISIBLE);
        } else {
            holder.imgLocalEdit.setVisibility(View.GONE);
        }

        // Click en editar
        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(fruit);
            }
        });
    }

    // Método público y estático para obtener emoji por ID
    public static String getFruitEmoji(int fruitId) {
        if (FRUIT_EMOJIS.containsKey(fruitId)) {
            return FRUIT_EMOJIS.get(fruitId);
        }
        return "\uD83C\uDF33"; // Default
    }

    @Override
    public int getItemCount() {
        return fruitList != null ? fruitList.size() : 0;
    }

    public void updateList(List<Fruity> newList) {
        this.fruitList = newList;
        notifyDataSetChanged();
    }

    static class FruitViewHolder extends RecyclerView.ViewHolder {
        TextView tvEmoji, tvName, tvFamily, tvOrder, tvNutrition, tvId;
        ImageView imgLocalEdit;
        ImageButton btnEdit;

        public FruitViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEmoji = itemView.findViewById(R.id.tvFruitEmoji);
            tvName = itemView.findViewById(R.id.tvFruitName);
            tvId = itemView.findViewById(R.id.tvFruitId);
            tvFamily = itemView.findViewById(R.id.tvFruitFamily);
            tvOrder = itemView.findViewById(R.id.tvFruitOrder);
            tvNutrition = itemView.findViewById(R.id.tvFruitNutrition);
            imgLocalEdit = itemView.findViewById(R.id.imgLocalEdit);
            btnEdit = itemView.findViewById(R.id.btnEdit);
        }
    }
}