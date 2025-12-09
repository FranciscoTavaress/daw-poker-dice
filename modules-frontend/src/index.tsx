import React from "react";
import { createRoot } from "react-dom/client";
import { createBrowserRouter, RouterProvider } from "react-router";
import { AuthProvider } from "./AuthContext";
import { Layout } from "./components/Layout";
import { Login } from "./components/Login";
import { Register } from "./components/Register";
import { UserProfile } from "./components/UserProfile";
import { HomePage } from "./components/HomePage";
import { CreateLobby } from "./components/CreateLobbyPage";
import { ProtectedRoute } from "./components/ProtectedRoute";
import { About } from "./components/About";
import { Invitation } from "./components/Invitation";
import { Lobbies } from "./components/Lobbies";
import { LobbyView } from "./components/LobbyView";
import { LobbyRoom } from "./components/LobbyRoom";

const router = createBrowserRouter([
  {
    path: "/",
    element: <Layout />,
    children: [
      {
        index: true,
        element: <HomePage />,
      },
      {
        path: "login",
        element: <Login />,
      },
      {
        path: "register",
        element: <Register />,
      },
      {
        path: "about",
        element: <About />,
      },
      {
        path: "invitation",
        element: (
          <ProtectedRoute>
            <Invitation />
          </ProtectedRoute>
        ),
      },
      {
        path: "me",
        element: (
          <ProtectedRoute>
            <UserProfile />
          </ProtectedRoute>
        ),
      },
      {
        path: "create-lobby",
        element: (
          <ProtectedRoute>
            <CreateLobby />
          </ProtectedRoute>
        ),
      },
      {
        path: "lobbies",
        element: (
          <ProtectedRoute>
            <Lobbies />
          </ProtectedRoute>
        ),
      },
      {
        path: "lobbies/:id/view",
        element: (
          <ProtectedRoute>
            <LobbyView />
          </ProtectedRoute>
        ),
      },
      {
        path: "lobby/:id",
        element: (
          <ProtectedRoute>
            <LobbyRoom />
          </ProtectedRoute>
        ),
      }
      // {
      //   path: "events/:eventId",
      //   element: <EventDetails />,
      // },
    ],
  },
]);

createRoot(document.getElementById("container")!).render(
  <AuthProvider>
    <RouterProvider router={router} />
  </AuthProvider>
);
