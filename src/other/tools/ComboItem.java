/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

/**
 *
 * @author rusir
 */
public class ComboItem {
        private String key;
        private String value;

        public ComboItem(String value, String key) {
            this.value = value;
            this.key = key;
        }

        @Override
        public String toString() {
            return value.toString();
        }

        public String getKey() {
            return key;
        }

        public String getValue() {
            return value;
        }
    
}
