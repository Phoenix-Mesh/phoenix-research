// SPDX-License-Identifier: Apache-2.0

package com.phoenix.research.tracer.sample;

/** A small Strategy with a static field and an exception, traced by the tests. */
public final class Shop {

    interface Discount {
        int apply(int price);
    }

    static final class Half implements Discount {
        @Override
        public int apply(int price) {
            return price / 2;
        }
    }

    static final class Broken implements Discount {
        @Override
        public int apply(int price) {
            throw new IllegalStateException("no discount today");
        }
    }

    static Shop current;

    private Discount discount;

    void use(Discount discount) {
        this.discount = discount;
    }

    int sell(int price) {
        return discount.apply(price);
    }

    public static void main(String[] args) {
        Shop shop = new Shop();
        current = shop;
        shop.use(new Half());
        shop.sell(10);
        shop.use(new Broken());
        try {
            shop.sell(10);
        } catch (IllegalStateException expected) {
            shop.use(null);
        }
    }
}
