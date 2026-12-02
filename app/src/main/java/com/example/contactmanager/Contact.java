
package com.example.contactmanager;
final class Contact {

    final long id;
    final String name;
    final String phone;

    Contact(long id, String name, String phone) {

        this.id = id;
        this.name = name;
        this.phone = phone;
    }

    @Override
    public String toString() {

        return "#" + id + " " + name + "\n" + phone;
    }
}