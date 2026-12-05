package com.nwd.radio.service.data

import android.os.Parcel
import android.os.Parcelable

data class Frequency(val band: Byte, val ps: String?, val frequency: Int) : Parcelable {
    override fun describeContents() = 0

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeByte(band)
        dest.writeString(ps)
        dest.writeInt(frequency)
    }

    companion object {
        @JvmField
        val CREATOR = object : Parcelable.Creator<Frequency> {
            override fun createFromParcel(source: Parcel) =
                Frequency(source.readByte(), source.readString(), source.readInt())

            override fun newArray(size: Int): Array<Frequency?> = arrayOfNulls(size)
        }
    }
}
