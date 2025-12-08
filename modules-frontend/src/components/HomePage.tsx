import { Link } from "react-router";
import "../styles/home.css";

export function HomePage() {
  return (
    <>
      <div className="home-container screen-fade">
        <h1 className="home-title">CHELAS POKER DICE</h1>

        <p className="home-subtitle">
          Welcome to the ultimate dice showdown!
        </p>

        <p className="home-description">
          Create a lobby, join your friends, roll the dice and dominate the table in pure neon style.
        </p>
        <div className="home-about-wrapper">
          <Link to="/about" className="home-about-btn">
            ABOUT
          </Link>
        </div>
      </div>
    </>
  );
}
