// Use same hostname as frontend but port 8080 for backend
const API_BASE = `http://${window.location.hostname}:8080`;

export interface ApiError {
  message: string;
}

export interface User {
  id: number;
  username: string;
}

export interface Favorite {
  id: number;
  siteId: number;
  siteName: string;
  lineDesignation: string;
  direction: string;
  groupId: number | null;
}

export interface FavoriteGroup {
  id: number;
  name: string;
}

export interface Site {
  siteId: number;
  name: string;
}

export interface Departure {
  lineDesignation: string;
  transportMode: string;
  destination: string;
  display: string;
  scheduled: string;
  expected: string;
}

class ApiClient {
  private async request<T>(path: string, options?: RequestInit): Promise<T> {
    const response = await fetch(`${API_BASE}${path}`, {
      ...options,
      credentials: 'include',
      headers: {
        'Content-Type': 'application/json',
        ...options?.headers,
      },
    });

    if (!response.ok) {
      const error = await response.json().catch(() => ({ message: 'Request failed' }));
      throw new Error(error.message || `HTTP ${response.status}`);
    }

    if (response.status === 204) {
      return undefined as T;
    }

    return response.json();
  }

  // Auth endpoints
  async register(username: string, password: string): Promise<User> {
    return this.request('/api/auth/register', {
      method: 'POST',
      body: JSON.stringify({ username, password }),
    });
  }

  async login(username: string, password: string): Promise<User> {
    return this.request('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify({ username, password }),
    });
  }

  async logout(): Promise<void> {
    return this.request('/api/auth/logout', {
      method: 'POST',
    });
  }

  // Sites endpoints
  async searchSites(query: string): Promise<Site[]> {
    return this.request(`/api/sites?query=${encodeURIComponent(query)}`);
  }

  async getDepartures(siteId: number): Promise<Departure[]> {
    return this.request(`/api/sites/${siteId}/departures`);
  }

  // Groups endpoints
  async getGroups(): Promise<FavoriteGroup[]> {
    return this.request('/api/groups');
  }

  async createGroup(name: string): Promise<FavoriteGroup> {
    return this.request('/api/groups', {
      method: 'POST',
      body: JSON.stringify({ name }),
    });
  }

  async updateGroup(id: number, name: string): Promise<FavoriteGroup> {
    return this.request(`/api/groups/${id}`, {
      method: 'PUT',
      body: JSON.stringify({ name }),
    });
  }

  async deleteGroup(id: number): Promise<void> {
    return this.request(`/api/groups/${id}`, {
      method: 'DELETE',
    });
  }

  // Favorites endpoints
  async getFavorites(groupId?: number | 'default'): Promise<Favorite[]> {
    const params = groupId !== undefined ? `?groupId=${groupId}` : '';
    return this.request(`/api/favorites${params}`);
  }

  async addFavorite(favorite: Omit<Favorite, 'id'>): Promise<Favorite> {
    return this.request('/api/favorites', {
      method: 'POST',
      body: JSON.stringify(favorite),
    });
  }

  async deleteFavorite(id: number): Promise<void> {
    return this.request(`/api/favorites/${id}`, {
      method: 'DELETE',
    });
  }
}

export const api = new ApiClient();
