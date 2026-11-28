package com.bootcamp.food.project_food_ordering.common;

public final class OrderConstants {
  private OrderConstants() {}

    public static final String STATUS_PAYMENT_UNPAID = "UNPAID";
  public static final String STATUS_PENDING = "PENDING";
  public static final String PAYMENT_METHOD_WALLET = "WALLET";
    public static final String PICKUP_DINE_IN = "DINE_IN";
  public static final String PICKUP_TAKEAWAY = "TAKEAWAY";
  public static final String PICKUP_COUNTER = PICKUP_DINE_IN;


  public static final String ORDER_NUMBER_PREFIX = "FO-";
  public static final int ORDER_ITEM_QUANTITY = 1;
  public static final String PAYMENT_PAID = "PAID";

  public static final String STATUS_PREPARING = "PREPARING";
  public static final String STATUS_READY = "READY";
  public static final String STATUS_CANCEL = "CANCEL";
  public static final String STATUS_REFUNDED = "REFUNDED";

  public static final String ROLE_KITCHEN = "KITCHEN";
  public static final String ROLE_ADMIN = "ADMIN";

  public static String nextStatus(String current) {
    if (STATUS_PENDING.equals(current)) {
      return STATUS_PREPARING;
    }
    if (STATUS_PREPARING.equals(current)) {
      return STATUS_READY;
    }
    return null;
  }
}
