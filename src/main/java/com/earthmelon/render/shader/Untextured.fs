#version 450 core

// https://15462.courses.cs.cmu.edu/fall2021/article/17
// https://www.shadertoy.com/view/4t2cDy

in vec3 pass_position;
in vec3 pass_normal;

out vec4 out_Colour;

uniform vec4 tintColour;
uniform vec3 lightPos;
uniform vec3 ambient_colour;
uniform vec3 specular_colour;
uniform float specular_intensity;

uniform vec3 camera_position;

vec3 reflectAcrossNormal(vec3 vector, vec3 normal) {
    return vector - 2*dot(vector,normal)*-normal;
}

void main(){
        float ka = .03;
        float kd = .9;
        float ks = .6;

        vec3 lt_direct_dir = normalize(lightPos-pass_position);
        vec3 reflected = reflectAcrossNormal(normalize(camera_position-pass_position), -pass_normal);

        vec3 direct_colour = vec3(tintColour.r, tintColour.g, tintColour.b);

        vec3 fragment_colour = ka*ambient_colour +
        kd*dot(lt_direct_dir,normalize(-pass_normal))*direct_colour +
        ks*pow(dot(lt_direct_dir, reflected),specular_intensity)*specular_colour;
        out_Colour = vec4(fragment_colour, tintColour.a);
}


