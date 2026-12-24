import bannerImg from '../assets/home/account-banner.jpg';

// A slim, shared image banner for every "my account" page (profile,
// orders, wishlist, notifications) — gives that whole section a
// consistent identity instead of each page just opening on a bare
// white title like a half-finished admin panel.
export default function AccountBanner({ title, subtitle }) {
  return (
    <section className="relative flex h-36 items-end overflow-hidden md:h-44">
      <img
        src={bannerImg}
        alt=""
        aria-hidden="true"
        className="absolute inset-0 h-full w-full object-cover object-center"
      />
      <div className="absolute inset-0 bg-gradient-to-t from-[#1c1712]/80 via-[#1c1712]/40 to-[#1c1712]/10" />

      <div className="relative mx-auto w-full max-w-6xl px-4 pb-5 md:px-6 md:pb-6">
        <h1 className="text-xl font-semibold text-white md:text-2xl">{title}</h1>
        {subtitle && <p className="mt-1 text-sm text-white/70">{subtitle}</p>}
      </div>
    </section>
  );
}
