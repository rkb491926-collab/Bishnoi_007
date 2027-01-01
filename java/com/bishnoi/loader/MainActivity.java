ImageView headerLogo = new ImageView(this);
headerLogo.setImageResource(R.drawable.bg_bishnoi_loader);
headerLogo.setAdjustViewBounds(true);
LinearLayout.LayoutParams headerLogoParams = new LinearLayout.LayoutParams(180, 180);
headerLogoParams.bottomMargin = 16;
headerLogo.setLayoutParams(headerLogoParams);
rootLayout.addView(headerLogo, 0);
