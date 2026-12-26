import { FaBed, FaFacebookF, FaInstagram, FaTwitter } from 'react-icons/fa'

export default function Footer() {
  return <footer className="footer mt-auto"><div className="container"><div className="row gy-4"><div className="col-lg-4"><div className="brand footer-brand"><FaBed /> Stay<span>Book</span></div><p>Find comfortable stays and memorable destinations around the world.</p></div><div className="col-6 col-lg-2"><h6>Explore</h6><a href="/hotels">Hotels</a><a href="/hotels">Destinations</a></div><div className="col-6 col-lg-3"><h6>Support</h6><a href="#top">Help center</a><a href="#top">Terms & privacy</a></div><div className="col-lg-3"><h6>Follow us</h6><div className="socials"><span><FaFacebookF /></span><span><FaInstagram /></span><span><FaTwitter /></span></div></div></div><hr /><div className="footer-bottom">© {new Date().getFullYear()} StayBook. All rights reserved.</div></div></footer>
}
