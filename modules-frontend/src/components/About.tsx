import React, { useState } from "react";
import "../styles/about.css"

type Tab = "gameplay" | "project";


export function About() {
    const [activeTab, setActiveTab] = useState<Tab>("gameplay")

    return (
    <section className="about-section">
      <div className="about-card screen-fade">
        <h2 className="about-title">About</h2>

        {/* Tabs */}
        <div className="about-tabs">
          <button
            className={
              "about-tab-btn" +
              (activeTab === "gameplay" ? " about-tab-btn-active" : "")
            }
            onClick={() => setActiveTab("gameplay")}
          >
            Gameplay Overview
          </button>
          <button
            className={
              "about-tab-btn" +
              (activeTab === "project" ? " about-tab-btn-active" : "")
            }
            onClick={() => setActiveTab("project")}
          >
            About this Project
          </button>
        </div>

        {/* Conteúdo */}
        <div className="about-content">
          {activeTab === "gameplay" && (
            <div>
              <h3 className="about-content-title">Gameplay Overview</h3>
              <p className="about-text">
                Poker Dice is played with 5 special dice featuring playing card
                suits (9, 10, Jack, Queen, King, Ace) instead of numbers.
                Players roll the dice and try to form the best poker hand
                possible. Each player typically gets up to 3 rolls per turn,
                choosing which dice to keep and which to re-roll. After the
                final roll, the player with the highest-ranking poker hand wins
                the round. Common hands include pairs, three/four of a kind,
                full house, and five of a kind.
              </p>
              <p className="about-text">
                <a
                  href="https://en.wikipedia.org/wiki/Poker_dice"
                  target="_blank"
                  rel="noreferrer"
                  className="about-link"
                >
                  Learn more on Wikipedia
                </a>
              </p>
            </div>
          )}

          {activeTab === "project" && (
            <div>
              <h3 className="about-content-title">About this Project</h3>
              <p className="about-text">
                This application was developed as part of the Web Application 
                Development (DAW) course at Instituto Superior de Engenharia de
                Lisboa (ISEL), for the Computer Engineering and Computers degree
                (LEIC). Developed during the 2025/2026 Winter Semester by Group
                28, class 52D:
              </p>
              <ul className="about-list">
                <li>Radesh Govind</li>
                <li>Francisco Tavares</li>
                <li>Martim Monteiro</li>
              </ul>
            </div>
          )}
        </div>
      </div>
    </section>
  )
}