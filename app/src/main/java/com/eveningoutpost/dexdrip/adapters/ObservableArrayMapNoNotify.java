package com.eveningoutpost.dexdrip.adapters;
/*
 * Copyright (C) 2015 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import androidx.databinding.MapChangeRegistry;
import androidx.databinding.ObservableMap;

import java.util.HashMap;

// Fork: this class used to extend androidx.collection.ArrayMap. Compose needs androidx.collection
// 1.4, whose ArrayMap declares get() both as get(K) and get(Object), so a Java subclass can no
// longer override get(), which PrefsViewString and PrefsViewImpl must do. Nothing uses the
// ArrayMap-only methods (keyAt, removeAt, setValueAt...), so it now extends HashMap and keeps the
// same Map behaviour and change notifications.
public class ObservableArrayMapNoNotify<K, V> extends HashMap<K, V> implements ObservableMap<K, V> {

    private transient MapChangeRegistry mListeners;

    @Override
    public void addOnMapChangedCallback(
            OnMapChangedCallback<? extends ObservableMap<K, V>, K, V> listener) {
        if (mListeners == null) {
            mListeners = new MapChangeRegistry();
        }
        mListeners.add(listener);
    }

    @Override
    public void removeOnMapChangedCallback(
            OnMapChangedCallback<? extends ObservableMap<K, V>, K, V> listener) {
        if (mListeners != null) {
            mListeners.remove(listener);
        }
    }

    @Override
    public void clear() {
        boolean wasEmpty = isEmpty();
        if (!wasEmpty) {
            super.clear();
            notifyChange(null);
        }
    }

    @Override
    public V put(K k, V v) {
        super.put(k, v);
        notifyChange(k);
        return v;
    }

    @SuppressWarnings({"WeakerAccess", "UnusedReturnValue"})
    public V putNoNotify(K k, V v) {
        super.put(k, v);
        return v;
    }

    @Override
    public V remove(Object key) {
        final V value = super.remove(key);
        if (value != null) {
            notifyChange(key);
        }
        return value;
    }

    private void notifyChange(Object key) {
        if (mListeners != null) {
            mListeners.notifyCallbacks(this, 0, key);
        }
    }
}
