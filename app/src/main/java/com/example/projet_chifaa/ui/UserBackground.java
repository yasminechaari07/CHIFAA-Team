package com.example.projet_chifaa.ui;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.projet_chifaa.R;

import java.util.Objects;

/**
 * Fond aux rubans roses de l'espace de l'utilisatrice.
 *
 * <p>L'image remplit l'écran sans être déformée : ce qui dépasse est coupé, comme avec
 * « centerCrop ». Un fond de fenêtre en XML ne sait pas le faire. En mode sombre, un voile
 * assombrit l'image pour que les textes restent lisibles.</p>
 */
public final class UserBackground extends Drawable {

    private final Bitmap image;
    private final int veil;
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Matrix matrix = new Matrix();

    private UserBackground(Context context) {
        image = ((BitmapDrawable) Objects.requireNonNull(
                context.getDrawable(R.drawable.bg_ribbons))).getBitmap();
        veil = context.getColor(R.color.user_background_veil);
    }

    /** À appeler dans onCreate de chaque activité de l'espace utilisatrice. */
    public static void apply(Activity activity) {
        activity.getWindow().setBackgroundDrawable(new UserBackground(activity));
    }

    @Override
    protected void onBoundsChange(@NonNull Rect bounds) {
        float scale = Math.max((float) bounds.width() / image.getWidth(),
                (float) bounds.height() / image.getHeight());
        matrix.setScale(scale, scale);
        matrix.postTranslate(bounds.left + (bounds.width() - image.getWidth() * scale) / 2,
                bounds.top + (bounds.height() - image.getHeight() * scale) / 2);
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        canvas.drawBitmap(image, matrix, paint);
        canvas.drawColor(veil);
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        paint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    /** L'image couvre tout l'écran : rien n'est à dessiner derrière. */
    @Override
    public int getOpacity() {
        return PixelFormat.OPAQUE;
    }
}
