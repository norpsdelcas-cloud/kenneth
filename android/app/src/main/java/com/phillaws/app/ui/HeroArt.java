package com.phillaws.app.ui;

import android.graphics.ImageDecoder;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;

import com.phillaws.app.R;

import java.io.IOException;

/**
 * Loads the PhilLaws artwork. ImageDecoder hands back an {@link Animatable} when the drawable is
 * an animated GIF, so dropping a GIF in place of the still plays it with no other change.
 */
final class HeroArt {

    private HeroArt() {
    }

    static void bind(ImageView view) {
        try {
            ImageDecoder.Source source =
                    ImageDecoder.createSource(view.getResources(), R.drawable.dashboard_hero);
            Drawable artwork = ImageDecoder.decodeDrawable(source);
            view.setImageDrawable(artwork);
            if (artwork instanceof Animatable) {
                ((Animatable) artwork).start();
            }
        } catch (IOException e) {
            view.setImageResource(R.drawable.dashboard_hero);
        }
    }
}
