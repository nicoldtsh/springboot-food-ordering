package com.bootcamp.food.project_food_ordering.common;

import java.time.format.DateTimeFormatter;

public final class WalletConstants {
  private WalletConstants() {}

  public static final String TYPE_TOP_UP = "TOP_UP";
  public static final String TYPE_PAY = "PAYMENT";
  public static final String TYPE_REFUND = "REFUND";

  public static final String TX_PREFIX = "WT-";
  public static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.BASIC_ISO_DATE;
  public static final int DAILY_SEQ_WIDTH = 4;

  public static final String PAYMENT_UNPAID = "UNPAID";
  public static final String PAYMENT_PAID = "PAID";
}
