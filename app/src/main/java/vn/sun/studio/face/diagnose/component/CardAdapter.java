package vn.sun.studio.face.diagnose.component;

import static vn.sun.studio.face.diagnose.library.ViewHelper.rotateBitmap;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONException;

import java.io.File;
import java.util.List;

import vn.sun.studio.face.diagnose.R;
import vn.sun.studio.face.diagnose.library.HistoryObject;
import vn.sun.studio.face.diagnose.library.ResultCheckHelper;
import vn.sun.studio.face.diagnose.library.ResultDetailsHelper;

public class CardAdapter extends RecyclerView.Adapter<CardAdapter.ViewHolder> {

    private List<HistoryObject> cardItemList;
    private OnItemClickListener listener;

    Context context;

    public interface OnItemClickListener {
        void onItemClick(HistoryObject currentItem);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public CardAdapter(Context context, List<HistoryObject> cardItemList) {
        this.context = context;
        this.cardItemList = cardItemList;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        ImageView imageView;
        TextView titleTextView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            imageView = itemView.findViewById(R.id.imageView);
            titleTextView = itemView.findViewById(R.id.titleTextView);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.component_card_item, parent, false);
        return new ViewHolder(view);
    }


    private String getPreviewAnce(HistoryObject currentItem) throws JSONException {
        ResultDetailsHelper resultDetailsHelper = new ResultDetailsHelper(context, currentItem.getResults());
        ResultCheckHelper resultCheckHelper = new ResultCheckHelper(context, currentItem.getResultsCheck());
        if(resultCheckHelper.hasAnce() || currentItem.getHasAnce()) {
            return resultDetailsHelper.getTopAnce();
        }
        return context.getString(R.string.noAncePreview);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, final int position) {
        HistoryObject currentItem = cardItemList.get(position);

        File imgFile = new File(currentItem.getImagePath());
        if(!imgFile.exists()) return;

        Bitmap imgFaceBitmap = BitmapFactory.decodeFile(currentItem.getImagePath());
        if(currentItem.getSource() == 1 && currentItem.getCameraRotated() == -1) {
            holder.imageView.setImageBitmap(imgFaceBitmap);
        } else {
            Bitmap rotatedBitmap = rotateBitmap(imgFaceBitmap, currentItem.getCameraRotated() == 0 ? 90 : -90);
            holder.imageView.setImageBitmap(rotatedBitmap);
        }
        try {
            holder.titleTextView.setText(Html.fromHtml(getPreviewAnce(currentItem)));
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(currentItem);
            }
        });
    }

    @Override
    public int getItemCount() {
        return cardItemList.size();
    }
}
