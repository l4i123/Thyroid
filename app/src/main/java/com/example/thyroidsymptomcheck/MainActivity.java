package com.example.thyroidsymptomcheck;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {//Екран. получава всички функции на Android Activity (жизнен цикъл, UI управление и т.н.)

    @Override
    protected void onCreate(Bundle savedInstanceState) {//Извиква се, когато екранът се създава. Пише код който ще се стартира
        super.onCreate(savedInstanceState);//"Изпълни и стандартното поведение на Activity." винаги е тук
        EdgeToEdge.enable(this);//ui стил
        setContentView(R.layout.activity_main);//свързва java code <-> xml дизайн
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            //"Когато има system bars (status bar, navigation bar), адаптирай layout-а."
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            //Взема размера на:
            //
            //горната лента (status bar)
            //
            //долната лента (navigation bar)
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            //Добавя padding, за да:
            //
            //✔️ Не се скрива съдържанието зад status bar-а
            //✔️ Не се реже от navigation bar-а
            return insets;

        });
    }
}