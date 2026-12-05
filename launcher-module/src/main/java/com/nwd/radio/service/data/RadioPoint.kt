package com.nwd.radio.service.data

import android.os.Parcel
import android.os.Parcelable

data class RadioPoint(val minimum: Int, val maximum: Int, val step: Int) : Parcelable {
    override fun describeContents() = 0

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeInt(minimum)
        dest.writeInt(maximum)
        dest.writeInt(step)
    }

    companion object {
        @JvmField
        val CREATOR = object : Parcelable.Creator<RadioPoint> {
            override fun createFromParcel(source: Parcel) =
                RadioPoint(source.readInt(), source.readInt(), source.readInt())

            override fun newArray(size: Int): Array<RadioPoint?> = arrayOfNulls(size)
        }
    }
}
