#version 450 core

// https://15462.courses.cs.cmu.edu/fall2021/article/17
// https://www.shadertoy.com/view/4t2cDy

in vec3 pass_position;
in vec3 pass_normal;

out vec4 out_Colour;

uniform vec4 tintColour;
uniform vec3 lightPos;

void main(){
        float ka = .03;
        float kd = .9;
        vec3 lt_direct_dir = normalize(lightPos-pass_position);
        vec3 ambient_colour = vec3(1.0);
        vec3 direct_colour = vec3(tintColour.r, tintColour.g, tintColour.b);
        vec3 fragment_colour = ka*ambient_colour + kd*dot(lt_direct_dir,normalize(pass_normal))*direct_colour;
        out_Colour = vec4(fragment_colour, tintColour.a);
}
