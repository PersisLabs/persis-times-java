package io.github.persislabs.persistimes.model.salat;

/**
 * Created by IntelliJ IDEA.
 * Project : persis-times-java
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 03/12/26
 * Time: 09.02
 */
/**
 * Ihtiyath (menit pengaman) per waktu salat, ditambahkan ke waktu hasil hisab lalu dibulatkan ke menit.
 *
 * <pre>{@code
 * Ihtiyath iht = Ihtiyath.builder().subuh(2).magrib(2).isya(2).build();
 * Ihtiyath semua = Ihtiyath.semua(2);
 * }</pre>
 *
 * <p>Seperti versi Dart, Duha memakai ihtiyath {@link #syuruk()} dan Nisfu Lail memakai {@link #magrib()}, jadi
 * keduanya tidak punya isian sendiri.
 *
 * @param subuh menit untuk Subuh
 * @param syuruk menit untuk Syuruk (juga Duha)
 * @param zuhur menit untuk Zuhur
 * @param asar menit untuk Asar
 * @param magrib menit untuk Magrib (juga Nisfu Lail)
 * @param isya menit untuk Isya
 */
public record Ihtiyath(int subuh, int syuruk, int zuhur, int asar, int magrib, int isya) {

    /** Tanpa ihtiyath (semua 0 menit). */
    public static final Ihtiyath NONE = new Ihtiyath(0, 0, 0, 0, 0, 0);

    /** Ihtiyath yang sama untuk semua waktu. */
    public static Ihtiyath semua(int menit) {
        return new Ihtiyath(menit, menit, menit, menit, menit, menit);
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Salinan yang bisa diubah sebagian: {@code iht.toBuilder().isya(3).build()}. */
    public Builder toBuilder() {
        return new Builder().subuh(subuh).syuruk(syuruk).zuhur(zuhur).asar(asar).magrib(magrib).isya(isya);
    }

    /** Builder {@link Ihtiyath}; waktu yang tidak diisi bernilai 0. */
    public static final class Builder {
        private int subuh;
        private int syuruk;
        private int zuhur;
        private int asar;
        private int magrib;
        private int isya;

        private Builder() {
        }

        /** Isi semua waktu sekaligus; bisa ditimpa per waktu setelahnya. */
        public Builder semua(int menit) {
            return subuh(menit).syuruk(menit).zuhur(menit).asar(menit).magrib(menit).isya(menit);
        }

        public Builder subuh(int menit) {
            this.subuh = menit;
            return this;
        }

        public Builder syuruk(int menit) {
            this.syuruk = menit;
            return this;
        }

        public Builder zuhur(int menit) {
            this.zuhur = menit;
            return this;
        }

        public Builder asar(int menit) {
            this.asar = menit;
            return this;
        }

        public Builder magrib(int menit) {
            this.magrib = menit;
            return this;
        }

        public Builder isya(int menit) {
            this.isya = menit;
            return this;
        }

        public Ihtiyath build() {
            return new Ihtiyath(subuh, syuruk, zuhur, asar, magrib, isya);
        }
    }
}
